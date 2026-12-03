package com.locker.dao;

import com.locker.modelo.casillero.Casillero;
import com.locker.modelo.casillero.EstadoCasillero;

import java.util.List;
import java.util.Optional;

public interface CasilleroDAO {

    List<Casillero> listarPorZona(long idZona);

    Optional<Casillero> buscarPorCodigo(long idZona, String codigo);

    int contarPorZona(long idZona);

    void insertarTodos(List<Casillero> casilleros);

    void actualizarEstado(long idCasillero, EstadoCasillero.Tipo tipo);
}
