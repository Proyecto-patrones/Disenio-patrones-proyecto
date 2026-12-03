package com.locker.modelo.reserva;

import com.locker.excepcion.OperacionNoPermitidaException;
import com.locker.modelo.casillero.EstadoCasillero;

import java.time.LocalDateTime;

// State: cancelada o no recogida a tiempo
public class EstadoCancelada implements EstadoReserva {

    @Override
    public void entregarLlave(Reserva r) {
        throw new OperacionNoPermitidaException("La reserva fue cancelada.");
    }

    @Override
    public void devolverLlave(Reserva r, LocalDateTime ahora) {
        throw new OperacionNoPermitidaException("La reserva fue cancelada.");
    }

    @Override
    public void cancelar(Reserva r) {
        throw new OperacionNoPermitidaException("La reserva fue cancelada.");
    }

    @Override
    public void cumplirTiempo(Reserva r) {
        throw new OperacionNoPermitidaException("La reserva fue cancelada.");
    }

    @Override
    public void expirarRecojo(Reserva r) {
        throw new OperacionNoPermitidaException("La reserva fue cancelada.");
    }

    @Override
    public void actualizarPorTiempo(Reserva r, LocalDateTime ahora) {
    }

    @Override
    public LocalDateTime finDeOcupacion(Reserva r) {
        return null;
    }

    @Override
    public EstadoCasillero.Tipo tipoCasillero() {
        return EstadoCasillero.Tipo.DISPONIBLE;
    }

    @Override
    public String nombre() {
        return "CANCELADA";
    }
}
