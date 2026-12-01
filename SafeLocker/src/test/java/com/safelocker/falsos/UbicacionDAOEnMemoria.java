package com.safelocker.falsos;

import com.safelocker.dao.UbicacionDAO;
import com.safelocker.modelo.casillero.Lugar;
import com.safelocker.modelo.casillero.Zona;

import java.util.List;

/** Las 3 zonas reales de la universidad; cada consulta devuelve objetos nuevos. */
public class UbicacionDAOEnMemoria implements UbicacionDAO {

    @Override
    public List<Lugar> listarLugares() {
        Lugar lugar1 = new Lugar(1, "Lugar 1");
        lugar1.agregar(new Zona(1, 1, "Zona 1", 5, 23));
        Lugar lugar2 = new Lugar(2, "Lugar 2");
        lugar2.agregar(new Zona(2, 2, "Zona 2", 5, 19));
        lugar2.agregar(new Zona(3, 2, "Zona 3", 5, 17));
        return List.of(lugar1, lugar2);
    }
}
