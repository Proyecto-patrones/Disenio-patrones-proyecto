package com.safelocker.modelo.reserva;

import com.safelocker.excepcion.OperacionNoPermitidaException;
import com.safelocker.modelo.casillero.EstadoCasillero;

import java.time.LocalDateTime;

/** Estado concreto (como "EstadoPagado"): la llave ya fue entregada y la reserva está en curso. */
public class EstadoActiva implements EstadoReserva {

    @Override
    public void entregarLlave(Reserva r) {
        throw new OperacionNoPermitidaException("La llave ya fue entregada.");
    }

    @Override
    public void devolverLlave(Reserva r) {
        r.setEstado(new EstadoFinalizada());      // devolvió a tiempo
    }

    @Override
    public void cancelar(Reserva r) {
        throw new OperacionNoPermitidaException("No se puede cancelar: la reserva ya empezó (llave entregada).");
    }

    @Override
    public void cumplirTiempo(Reserva r) {
        r.setEstado(new EstadoTiempoCumplido());  // se acabó el plazo sin devolver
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
