package com.safelocker.dao.mysql;

import com.safelocker.config.ConexionBD;
import com.safelocker.dao.AlumnoDAO;
import com.safelocker.modelo.persona.Alumno;
import com.safelocker.modelo.persona.EstadoPersona;
import com.safelocker.modelo.persona.Persona;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class AlumnoDAOMySQL extends PersonaDAOMySQL implements AlumnoDAO {

    public AlumnoDAOMySQL(ConexionBD conexionBD) {
        super(conexionBD);
    }

    @Override
    public long insertar(Persona persona) {
        Alumno a = (Alumno) persona;   // este DAO solo guarda alumnos
        String sql = "INSERT INTO persona (codigo_estudiante, dni, nombres, apellidos, telefono, "
                + "correo_universitario, tipo, carrera_area, estado) VALUES (?,?,?,?,?,?,'ALUMNO',?,?)";
        try (Connection c = abrir(); PreparedStatement ps = preparar(c, sql)) {
            ps.setString(1, a.getCodigoEstudiante());
            ps.setString(2, a.getDni());
            ps.setString(3, a.getNombres());
            ps.setString(4, a.getApellidos());
            ps.setString(5, a.getTelefono());
            ps.setString(6, a.getCorreo());
            ps.setString(7, a.getCarrera());
            ps.setString(8, a.getEstado().name());
            return ejecutarInsercion(ps);
        } catch (SQLException e) {
            throw error(e);
        }
    }

    @Override
    public Optional<Alumno> buscarPorCodigo(String codigoEstudiante) {
        String sql = "SELECT id, codigo_estudiante, dni, nombres, apellidos, telefono, "
                + "correo_universitario, carrera_area, estado FROM persona "
                + "WHERE tipo = 'ALUMNO' AND codigo_estudiante = ?";
        try (Connection c = abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, codigoEstudiante);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw error(e);
        }
    }

    /** Convierte la fila actual en Alumno (también la usa ReservaDAOMySQL en sus JOIN). */
    static Alumno mapear(ResultSet rs) throws SQLException {
        return new Alumno(rs.getLong("id"), rs.getString("codigo_estudiante"), rs.getString("dni"),
                rs.getString("nombres"), rs.getString("apellidos"), rs.getString("telefono"),
                rs.getString("correo_universitario"), rs.getString("carrera_area"),
                EstadoPersona.valueOf(rs.getString("estado")));
    }
}
