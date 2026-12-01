package com.safelocker.dao.mysql;

import com.safelocker.config.ConexionBD;
import com.safelocker.dao.CasilleroDAO;
import com.safelocker.modelo.casillero.Casillero;
import com.safelocker.modelo.casillero.EstadoCasillero;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CasilleroDAOMySQL extends DAOMySQL implements CasilleroDAO {

    private static final String SELECT = "SELECT id, zona_id, codigo, estado FROM casillero ";

    public CasilleroDAOMySQL(ConexionBD conexionBD) {
        super(conexionBD);
    }

    @Override
    public List<Casillero> listarPorZona(long idZona) {
        try (Connection c = abrir(); PreparedStatement ps = c.prepareStatement(SELECT + "WHERE zona_id = ? ORDER BY codigo")) {
            ps.setLong(1, idZona);
            try (ResultSet rs = ps.executeQuery()) {
                List<Casillero> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw error(e);
        }
    }

    @Override
    public Optional<Casillero> buscarPorCodigo(long idZona, String codigo) {
        try (Connection c = abrir(); PreparedStatement ps = c.prepareStatement(SELECT + "WHERE zona_id = ? AND codigo = ?")) {
            ps.setLong(1, idZona);
            ps.setString(2, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw error(e);
        }
    }

    @Override
    public int contarPorZona(long idZona) {
        try (Connection c = abrir(); PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM casillero WHERE zona_id = ?")) {
            ps.setLong(1, idZona);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw error(e);
        }
    }

    /** Inserta todos en una sola transacción: o se crean los casilleros de la zona completos o ninguno. */
    @Override
    public void insertarTodos(List<Casillero> casilleros) {
        String sql = "INSERT INTO casillero (zona_id, codigo, estado) VALUES (?,?,?)";
        try (Connection c = abrir()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                for (Casillero casillero : casilleros) {
                    ps.setLong(1, casillero.getZonaId());
                    ps.setString(2, casillero.getCodigo());
                    ps.setString(3, casillero.getEstado().getTipo().name());
                    ps.addBatch();
                }
                ps.executeBatch();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw error(e);
        }
    }

    @Override
    public void actualizarEstado(long idCasillero, EstadoCasillero.Tipo tipo) {
        try (Connection c = abrir(); PreparedStatement ps = c.prepareStatement("UPDATE casillero SET estado = ? WHERE id = ?")) {
            ps.setString(1, tipo.name());
            ps.setLong(2, idCasillero);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw error(e);
        }
    }

    private Casillero mapear(ResultSet rs) throws SQLException {
        return new Casillero(rs.getLong("id"), rs.getLong("zona_id"), rs.getString("codigo"),
                new EstadoCasillero(EstadoCasillero.Tipo.valueOf(rs.getString("estado"))));
    }
}
