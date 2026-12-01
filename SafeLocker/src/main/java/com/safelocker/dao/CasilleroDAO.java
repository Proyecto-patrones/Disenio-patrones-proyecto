package com.safelocker.dao;

import com.safelocker.modelo.casillero.Casillero;
import com.safelocker.modelo.casillero.EstadoCasillero;

import java.util.List;
import java.util.Optional;

public interface CasilleroDAO {

    List<Casillero> listarPorZona(long idZona);

    Optional<Casillero> buscarPorCodigo(long idZona, String codigo);

    int contarPorZona(long idZona);

    void insertarTodos(List<Casillero> casilleros);

    void actualizarEstado(long idCasillero, EstadoCasillero.Tipo tipo);
}
