package com.locker.dao;

import com.locker.modelo.reserva.Reserva;

import java.util.List;
import java.util.Optional;

public interface ReservaDAO {

    long insertar(Reserva reserva);

    void actualizarEstado(Reserva reserva);

    Optional<Reserva> buscarVigentePorAlumno(String codigoEstudiante);

    List<Reserva> listarVigentes();

    List<Reserva> listarPorEstado(String nombreEstado);

    int contarPorEstado(String nombreEstado);

    boolean existenReservasDePersona(long idPersona);
}
