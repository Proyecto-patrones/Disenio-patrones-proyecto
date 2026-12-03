package com.locker.modelo.reserva;

import com.locker.excepcion.OperacionNoPermitidaException;
import com.locker.modelo.casillero.EstadoCasillero;

import java.time.LocalDateTime;

// State: llave entregada, reserva en curso
public class EstadoActiva implements EstadoReserva {

    @Override
    public void entregarLlave(Reserva r) {
        throw new OperacionNoPermitidaException("La llave ya fue entregada.");
    }

    @Override
    public void devolverLlave(Reserva r, LocalDateTime ahora) {
        if (ahora.isBefore(r.getInicio())) {
            r.setEstado(new EstadoCancelada());
        } else {
            r.setEstado(new EstadoFinalizada());
        }
    }

    @Override
    public void cancelar(Reserva r) {
        throw new OperacionNoPermitidaException("No se puede cancelar: la reserva ya empezó (llave entregada).");
    }

    @Override
    public void cumplirTiempo(Reserva r) {
        r.setEstado(new EstadoTiempoCumplido());
    }

    @Override
    public void expirarRecojo(Reserva r) {
        throw new OperacionNoPermitidaException("La llave ya fue recogida.");
    }

    @Override
    public void actualizarPorTiempo(Reserva r, LocalDateTime ahora) {
        if (!ahora.isBefore(r.getFin())) {
            cumplirTiempo(r);
        }
    }

    @Override
    public LocalDateTime finDeOcupacion(Reserva r) {
        return r.getFin();
    }

    @Override
    public EstadoCasillero.Tipo tipoCasillero() {
        return EstadoCasillero.Tipo.OCUPADO;
    }

    @Override
    public String nombre() {
        return "ACTIVA";
    }
}
