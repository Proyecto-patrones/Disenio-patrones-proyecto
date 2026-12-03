package com.locker.modelo.reserva;

import com.locker.excepcion.OperacionNoPermitidaException;
import com.locker.modelo.casillero.EstadoCasillero;

import java.time.LocalDateTime;

// State: se acabo el plazo y la llave sigue sin devolverse
public class EstadoTiempoCumplido implements EstadoReserva {

    @Override
    public void entregarLlave(Reserva r) {
        throw new OperacionNoPermitidaException("La llave ya fue entregada y aún no se devuelve.");
    }

    @Override
    public void devolverLlave(Reserva r, LocalDateTime ahora) {
        r.setEstado(new EstadoFinalizada());
    }

    @Override
    public void cancelar(Reserva r) {
        throw new OperacionNoPermitidaException("No se puede cancelar: el plazo de la reserva ya se cumplió.");
    }

    @Override
    public void cumplirTiempo(Reserva r) {
        throw new OperacionNoPermitidaException("El tiempo de la reserva ya se cumplió.");
    }

    @Override
    public void expirarRecojo(Reserva r) {
        throw new OperacionNoPermitidaException("La llave ya fue recogida.");
    }

    @Override
    public void actualizarPorTiempo(Reserva r, LocalDateTime ahora) {
    }

    @Override
    public LocalDateTime finDeOcupacion(Reserva r) {
        return LocalDateTime.MAX;
    }

    @Override
    public EstadoCasillero.Tipo tipoCasillero() {
        return EstadoCasillero.Tipo.ATRASADO;
    }

    @Override
    public String nombre() {
        return "TIEMPO_CUMPLIDO";
    }
}
