package com.safelocker.modelo.reserva;

import com.safelocker.excepcion.OperacionNoPermitidaException;
import com.safelocker.modelo.casillero.EstadoCasillero;

import java.time.LocalDateTime;

/** Estado concreto final (como "EstadoCancelado"): se canceló antes de empezar o la llave no se recogió en 15 minutos (Cancelada / No recogida). */
public class EstadoCancelada implements EstadoReserva {

    @Override
    public void entregarLlave(Reserva r) {
        throw new OperacionNoPermitidaException("La reserva fue cancelada.");
    }

    @Override
    public void devolverLlave(Reserva r) {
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
        // estado final: el tiempo no lo cambia
    }

    @Override
    public LocalDateTime finDeOcupacion(Reserva r) {
        return null;   // ya no ocupa el casillero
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
