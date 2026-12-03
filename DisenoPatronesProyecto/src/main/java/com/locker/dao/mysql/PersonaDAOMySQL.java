package com.locker.dao.mysql;

import com.locker.config.ConexionBD;
import com.locker.dao.PersonaDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

abstract class PersonaDAOMySQL extends DAOMySQL implements PersonaDAO {

    protected PersonaDAOMySQL(ConexionBD conexionBD) {
        super(conexionBD);
    }

    @Override
    public boolean existeDni(String dni, Long idExcluido) {
        String sql = "SELECT COUNT(*) FROM persona WHERE dni = ? AND id <> ?";
        try (Connection c = abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, dni);
            ps.setLong(2, idExcluido == null ? 0L : idExcluido);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw error(e);
        }
    }

    protected long ejecutarInsercion(PreparedStatement ps) throws SQLException {
        ps.executeUpdate();
        try (ResultSet claves = ps.getGeneratedKeys()) {
            claves.next();
            return claves.getLong(1);
        }
    }

    protected PreparedStatement preparar(Connection c, String sql) throws SQLException {
        return c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
    }
}
