package com.safelocker.dao.mysql;

import com.safelocker.config.ConexionBD;
import com.safelocker.dao.ReservaDAO;
import com.safelocker.modelo.casillero.Casillero;
import com.safelocker.modelo.casillero.EstadoCasillero;
import com.safelocker.modelo.reserva.CatalogoEstados;
import com.safelocker.modelo.reserva.Reserva;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReservaDAOMySQL extends DAOMySQL implements ReservaDAO {

    private static final String SELECT =
            "SELECT r.id AS reserva_id, r.fecha, r.hora, r.dias, r.estado AS reserva_estado, r.empleado_id, "
            + "p.id, p.codigo_estudiante, p.dni, p.nombres, p.apellidos, p.telefono, "
            + "p.correo_universitario, p.carrera_area, p.estado, "
            + "c.id AS casillero_id, c.zona_id, c.codigo AS casillero_codigo, c.estado AS casillero_estado "
            + "FROM reserva r JOIN persona p ON p.id = r.alumno_id JOIN casillero c ON c.id = r.casillero_id ";

    private static final String VIGENTES = "r.estado IN ('PENDIENTE','ACTIVA','TIEMPO_CUMPLIDO') ";

    public ReservaDAOMySQL(ConexionBD conexionBD) {
        super(conexionBD);
    }

    @Override
    public long insertar(Reserva r) {
        String sql = "INSERT INTO reserva (alumno_id, casillero_id, empleado_id, fecha, hora, dias, estado) VALUES (?,?,?,?,?,?,?)";
        try (Connection c = abrir(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, r.getAlumno().getId());
            ps.setLong(2, r.getCasillero().getId());
            ps.setLong(3, r.getEmpleadoId());
            ps.setDate(4, Date.valueOf(r.getInicio().toLocalDate()));
            ps.setTime(5, Time.valueOf(r.getInicio().toLocalTime()));
            ps.setInt(6, r.getDias());
            ps.setString(7, r.getEstado().nombre());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                claves.next();
                return claves.getLong(1);
            }
        } catch (SQLException e) {
            throw error(e);
        }
    }

    @Override
    public void actualizarEstado(Reserva r) {
        try (Connection c = abrir(); PreparedStatement ps = c.prepareStatement("UPDATE reserva SET estado = ? WHERE id = ?")) {
            ps.setString(1, r.getEstado().nombre());
            ps.setLong(2, r.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw error(e);
        }
    }

    @Override
    public Optional<Reserva> buscarVigentePorAlumno(String codigoEstudiante) {
        List<Reserva> lista = consultar(SELECT + "WHERE p.codigo_estudiante = ? AND " + VIGENTES + "LIMIT 1", codigoEstudiante);
        return lista.stream().findFirst();
    }

    @Override
    public List<Reserva> listarVigentes() {
        return consultar(SELECT + "WHERE " + VIGENTES);
    }

    @Override
    public List<Reserva> listarPendientesDelDia(LocalDate dia) {
        return consultar(SELECT + "WHERE r.estado = 'PENDIENTE' AND r.fecha = ? ORDER BY r.hora", Date.valueOf(dia));
    }

    @Override
    public int contarPorEstado(String nombreEstado) {
        try (Connection c = abrir(); PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM reserva WHERE estado = ?")) {
            ps.setString(1, nombreEstado);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw error(e);
        }
    }

    @Override
    public boolean existenReservasDePersona(long idPersona) {
        String sql = "SELECT COUNT(*) FROM reserva WHERE alumno_id = ? OR empleado_id = ?";
        try (Connection c = abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, idPersona);
            ps.setLong(2, idPersona);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw error(e);
        }
    }

    /** Ejecuta un SELECT de reservas con parámetros opcionales y arma los objetos de dominio. */
    private List<Reserva> consultar(String sql, Object... parametros) {
        try (Connection c = abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setObject(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Reserva> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw error(e);
        }
    }

    private Reserva mapear(ResultSet rs) throws SQLException {
        Casillero casillero = new Casillero(rs.getLong("casillero_id"), rs.getLong("zona_id"),
                rs.getString("casillero_codigo"),
                new EstadoCasillero(EstadoCasillero.Tipo.valueOf(rs.getString("casillero_estado"))));
        LocalDateTime inicio = LocalDateTime.of(rs.getDate("fecha").toLocalDate(), rs.getTime("hora").toLocalTime());
        return new Reserva(rs.getLong("reserva_id"), AlumnoDAOMySQL.mapear(rs), casillero,
                rs.getLong("empleado_id"), inicio, rs.getInt("dias"), CatalogoEstados.desdeNombre(rs.getString("reserva_estado")));
    }
}
