package com.locker.dao.mysql;

import com.locker.config.ConexionBD;
import com.locker.dao.EmpleadoDAO;
import com.locker.modelo.persona.Administrador;
import com.locker.modelo.persona.Empleado;
import com.locker.modelo.persona.UsuarioSistema;
import com.locker.modelo.persona.EstadoPersona;
import com.locker.modelo.persona.Persona;
import com.locker.modelo.persona.Rol;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EmpleadoDAOMySQL extends PersonaDAOMySQL implements EmpleadoDAO {

    private static final String COLUMNAS =
            "SELECT id, dni, nombres, apellidos, telefono, rol, estado, clave_hash FROM persona WHERE tipo = 'EMPLEADO'";

    public EmpleadoDAOMySQL(ConexionBD conexionBD) {
        super(conexionBD);
    }

    @Override
    public long insertar(Persona persona) {
        UsuarioSistema e = (UsuarioSistema) persona;
        String sql = "INSERT INTO persona (dni, nombres, apellidos, telefono, tipo, rol, estado, clave_hash) "
                + "VALUES (?,?,?,?,'EMPLEADO',?,?,?)";
        try (Connection c = abrir(); PreparedStatement ps = preparar(c, sql)) {
            ps.setString(1, e.getDni());
            ps.setString(2, e.getNombres());
            ps.setString(3, e.getApellidos());
            ps.setString(4, e.getTelefono());
            ps.setString(5, e.getRol().name());
            ps.setString(6, e.getEstado().name());
            ps.setString(7, e.getClaveHash());
            return ejecutarInsercion(ps);
        } catch (SQLException ex) {
            throw error(ex);
        }
    }

    @Override
    public Optional<UsuarioSistema> buscarPorDni(String dni) {
        return buscarUno(COLUMNAS + " AND dni = ?", dni);
    }

    @Override
    public Optional<UsuarioSistema> buscarPorId(long id) {
        return buscarUno(COLUMNAS + " AND id = ?", String.valueOf(id));
    }

    @Override
    public List<UsuarioSistema> listar() {
        String sql = COLUMNAS + " AND estado <> 'ELIMINADO' ORDER BY id";
        try (Connection c = abrir(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<UsuarioSistema> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw error(e);
        }
    }

    @Override
    public void actualizar(UsuarioSistema e) {
        String sql = "UPDATE persona SET dni = ?, nombres = ?, apellidos = ?, telefono = ?, "
                + "rol = ?, estado = ?, clave_hash = ? WHERE id = ? AND tipo = 'EMPLEADO'";
        try (Connection c = abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, e.getDni());
            ps.setString(2, e.getNombres());
            ps.setString(3, e.getApellidos());
            ps.setString(4, e.getTelefono());
            ps.setString(5, e.getRol().name());
            ps.setString(6, e.getEstado().name());
            ps.setString(7, e.getClaveHash());
            ps.setLong(8, e.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw error(ex);
        }
    }

    @Override
    public void marcarEliminado(long id) {
        String sql = "UPDATE persona SET estado = 'ELIMINADO' WHERE id = ? AND tipo = 'EMPLEADO'";
        try (Connection c = abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw error(e);
        }
    }

    @Override
    public boolean existeAdministradorActivo() {
        String sql = "SELECT COUNT(*) FROM persona WHERE tipo = 'EMPLEADO' AND rol = 'ADMINISTRADOR' AND estado = 'ACTIVO'";
        try (Connection c = abrir(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1) > 0;
        } catch (SQLException e) {
            throw error(e);
        }
    }

    private Optional<UsuarioSistema> buscarUno(String sql, String parametro) {
        try (Connection c = abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw error(e);
        }
    }

    private UsuarioSistema mapear(ResultSet rs) throws SQLException {
        long id = rs.getLong("id");
        String dni = rs.getString("dni");
        String nombres = rs.getString("nombres");
        String apellidos = rs.getString("apellidos");
        String telefono = rs.getString("telefono");
        EstadoPersona estado = EstadoPersona.valueOf(rs.getString("estado"));
        String claveHash = rs.getString("clave_hash");
        if (Rol.valueOf(rs.getString("rol")) == Rol.ADMINISTRADOR) {
            return new Administrador(id, dni, nombres, apellidos, telefono, estado, claveHash);
        }
        return new Empleado(id, dni, nombres, apellidos, telefono, estado, claveHash);
    }
}
