package com.safelocker.modelo.reserva;

import com.safelocker.excepcion.OperacionNoPermitidaException;
import com.safelocker.modelo.casillero.EstadoCasillero;

import java.time.LocalDateTime;

/** Estado concreto (como "EstadoNuevo"): reservada, aún sin llave entregada. Toda reserva nace aquí. */
public class EstadoPendiente implements EstadoReserva {

    @Override
    public void entregarLlave(Reserva r) {
        r.setEstado(new EstadoActiva());          // transición válida
    }

    @Override
    public void devolverLlave(Reserva r) {
        throw new OperacionNoPermitidaException("Aún no se ha entregado la llave.");
    }

    @Override
    public void cancelar(Reserva r) {
        r.setEstado(new EstadoCancelada());       // transición válida
    }

    @Override
    public void cumplirTiempo(Reserva r) {
        throw new OperacionNoPermitidaException("La reserva aún no empezó: primero se entrega la llave.");
    }

    @Override
    public void expirarRecojo(Reserva r) {
        r.setEstado(new EstadoCancelada());       // no recogida en 15 minutos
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
