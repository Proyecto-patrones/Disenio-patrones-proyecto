package com.locker.dao.mysql;

import com.locker.config.ConexionBD;
import com.locker.dao.UbicacionDAO;
import com.locker.modelo.casillero.Sede;
import com.locker.modelo.casillero.Zona;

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
    public List<Sede> listarSedes() {
        String sql = "SELECT s.id AS sede_id, s.nombre AS sede_nombre, z.id AS zona_id, "
                + "z.nombre AS zona_nombre, z.filas, z.columnas "
                + "FROM sede s LEFT JOIN zona z ON z.sede_id = s.id ORDER BY s.id, z.id";
        try (Connection c = abrir(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            Map<Long, Sede> sedes = new LinkedHashMap<>();
            while (rs.next()) {
                long idSede = rs.getLong("sede_id");
                Sede sede = sedes.computeIfAbsent(idSede, id -> nuevaSede(id, rs));
                long idZona = rs.getLong("zona_id");
                if (!rs.wasNull()) {
                    sede.agregar(new Zona(idZona, idSede, rs.getString("zona_nombre"),
                            rs.getInt("filas"), rs.getInt("columnas")));
                }
            }
            return new ArrayList<>(sedes.values());
        } catch (SQLException e) {
            throw error(e);
        }
    }

    private Sede nuevaSede(long id, ResultSet rs) {
        try {
            return new Sede(id, rs.getString("sede_nombre"));
        } catch (SQLException e) {
            throw error(e);
        }
    }
}
