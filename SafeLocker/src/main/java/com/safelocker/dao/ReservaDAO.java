package com.safelocker.dao;

import com.safelocker.modelo.reserva.Reserva;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReservaDAO {

    long insertar(Reserva reserva);

    /** Guarda el estado actual de la reserva. */
    void actualizarEstado(Reserva reserva);

    /** Reserva vigente (PENDIENTE, ACTIVA o TIEMPO_CUMPLIDO) del alumno, si tiene una. */
    Optional<Reserva> buscarVigentePorAlumno(String codigoEstudiante);

    /** Todas las reservas vigentes del sistema. */
    List<Reserva> listarVigentes();

    /** Reservas PENDIENTES cuya fecha es el día indicado, ordenadas por hora. */
    List<Reserva> listarPendientesDelDia(LocalDate dia);

    /** Cuántas reservas hay actualmente en ese estado (PENDIENTE, ACTIVA...). */
    int contarPorEstado(String nombreEstado);

    /** ¿La persona (alumno o empleado) figura en alguna reserva? */
    boolean existenReservasDePersona(long idPersona);
}
