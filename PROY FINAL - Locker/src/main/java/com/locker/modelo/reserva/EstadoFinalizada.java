package com.locker.modelo.reserva;

import com.locker.excepcion.OperacionNoPermitidaException;
import com.locker.modelo.casillero.EstadoCasillero;

import java.time.LocalDateTime;

// State: llave devuelta
public class EstadoFinalizada implements EstadoReserva {

    @Override
    public void entregarLlave(Reserva r) {
        throw new OperacionNoPermitidaException("La reserva ya fue finalizada.");
    }

    @Override
    public void devolverLlave(Reserva r, LocalDateTime ahora) {
        throw new OperacionNoPermitidaException("La reserva ya fue finalizada.");
    }

    @Override
    public void cancelar(Reserva r) {
        throw new OperacionNoPermitidaException("La reserva ya fue finalizada.");
    }

    @Override
    public void cumplirTiempo(Reserva r) {
        throw new OperacionNoPermitidaException("La reserva ya fue finalizada.");
    }

    @Override
    public void expirarRecojo(Reserva r) {
        throw new OperacionNoPermitidaException("La reserva ya fue finalizada.");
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
        return "FINALIZADA";
    }
}
