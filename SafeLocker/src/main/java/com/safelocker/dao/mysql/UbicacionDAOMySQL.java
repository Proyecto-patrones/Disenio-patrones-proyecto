package com.safelocker.dao.mysql;

import com.safelocker.config.ConexionBD;
import com.safelocker.dao.UbicacionDAO;
import com.safelocker.modelo.casillero.Lugar;
import com.safelocker.modelo.casillero.Zona;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class UbicacionDAOMySQL extends DAOMySQL implements UbicacionDAO {

    public UbicacionDAOMySQL(ConexionBD conexionBD) {
        super(conexionBD);
    }

    @Override
    public List<Lugar> listarLugares() {
        String sql = "SELECT l.id AS lugar_id, l.nombre AS lugar_nombre, z.id AS zona_id, "
                + "z.nombre AS zona_nombre, z.filas, z.columnas "
                + "FROM lugar l LEFT JOIN zona z ON z.lugar_id = l.id ORDER BY l.id, z.id";
        try (Connection c = abrir(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            Map<Long, Lugar> lugares = new LinkedHashMap<>();
            while (rs.next()) {
                long idLugar = rs.getLong("lugar_id");
                Lugar lugar = lugares.computeIfAbsent(idLugar, id -> nuevoLugar(id, rs));
                long idZona = rs.getLong("zona_id");
                if (!rs.wasNull()) {
                    lugar.agregar(new Zona(idZona, idLugar, rs.getString("zona_nombre"),
                            rs.getInt("filas"), rs.getInt("columnas")));
                }
            }
            return new ArrayList<>(lugares.values());
        } catch (SQLException e) {
            throw error(e);
        }
    }

    private Lugar nuevoLugar(long id, ResultSet rs) {
        try {
            return new Lugar(id, rs.getString("lugar_nombre"));
        } catch (SQLException e) {
            throw error(e);
        }
    }
}
