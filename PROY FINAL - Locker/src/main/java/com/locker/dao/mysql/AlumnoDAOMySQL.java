package com.locker.dao.mysql;

import com.locker.config.ConexionBD;
import com.locker.dao.AlumnoDAO;
import com.locker.modelo.persona.Alumno;
import com.locker.modelo.persona.EstadoPersona;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class AlumnoDAOMySQL extends DAOMySQL implements AlumnoDAO {

    public AlumnoDAOMySQL(ConexionBD conexionBD) {
        super(conexionBD);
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

    static Alumno mapear(ResultSet rs) throws SQLException {
        return new Alumno(rs.getLong("id"), rs.getString("codigo_estudiante"), rs.getString("dni"),
                rs.getString("nombres"), rs.getString("apellidos"), rs.getString("telefono"),
                rs.getString("correo_universitario"), rs.getString("carrera_area"),
                EstadoPersona.valueOf(rs.getString("estado")));
    }
}
