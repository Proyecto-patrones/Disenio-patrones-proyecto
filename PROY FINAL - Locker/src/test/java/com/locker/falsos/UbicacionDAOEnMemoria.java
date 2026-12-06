package com.locker.falsos;

import com.locker.dao.UbicacionDAO;
import com.locker.modelo.casillero.Sede;
import com.locker.modelo.casillero.Zona;

import java.util.List;

public class UbicacionDAOEnMemoria implements UbicacionDAO {

    @Override
    public List<Sede> listarSedes() {
        Sede sede = new Sede(1, "Sede Principal");
        sede.agregar(new Zona(1, 1, "Zona 101", 5, 23));
        sede.agregar(new Zona(2, 1, "Zona 102", 5, 19));
        sede.agregar(new Zona(3, 1, "Zona 103", 5, 17));
        return List.of(sede);
    }
}
