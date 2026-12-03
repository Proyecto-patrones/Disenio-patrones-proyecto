package com.locker.modelo.reserva;

import com.locker.excepcion.OperacionNoPermitidaException;
import com.locker.modelo.casillero.EstadoCasillero;

import java.time.LocalDateTime;

// State: reserva hecha, la llave aun no se entrega
public class EstadoPendiente implements EstadoReserva {

    @Override
    public void entregarLlave(Reserva r) {
        r.setEstado(new EstadoActiva());
    }

    @Override
    public void devolverLlave(Reserva r, LocalDateTime ahora) {
        throw new OperacionNoPermitidaException("Aún no se ha entregado la llave.");
    }

    @Override
    public void cancelar(Reserva r) {
        r.setEstado(new EstadoCancelada());
    }

    @Override
    public void cumplirTiempo(Reserva r) {
        throw new OperacionNoPermitidaException("La reserva aún no empezó: primero se entrega la llave.");
    }

    @Override
    public void expirarRecojo(Reserva r) {
        r.setEstado(new EstadoCancelada());
    }

    @Override
    public void actualizarPorTiempo(Reserva r, LocalDateTime ahora) {
        if (ahora.isAfter(r.getLimiteRecojo())) {
            expirarRecojo(r);
        }
    }

    @Override
    public LocalDateTime finDeOcupacion(Reserva r) {
        return r.getFin();
    }

    @Override
    public EstadoCasillero.Tipo tipoCasillero() {
        return EstadoCasillero.Tipo.PENDIENTE;
    }

    @Override
    public String nombre() {
        return "PENDIENTE";
    }
}
