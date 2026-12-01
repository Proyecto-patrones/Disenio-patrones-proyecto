package com.safelocker.dao;

import com.safelocker.modelo.casillero.Lugar;

import java.util.List;

public interface UbicacionDAO {

    /** Lugares con sus zonas (sin casilleros cargados). */
    List<Lugar> listarLugares();
}
