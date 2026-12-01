package com.safelocker.modelo.reserva;

import com.safelocker.excepcion.OperacionNoPermitidaException;
import com.safelocker.modelo.casillero.EstadoCasillero;

import java.time.LocalDateTime;

/**
 * Estado concreto (como "EstadoEnviado"): se acabó el plazo pero el alumno aún no devuelve la
 * llave (reserva atrasada). El casillero sigue ocupado hasta que se reciba la llave.
 */
public class EstadoTiempoCumplido implements EstadoReserva {

    @Override
    public void entregarLlave(Reserva r) {
        throw new OperacionNoPermitidaException("La llave ya fue entregada y aún no se devuelve.");
    }

    @Override
    public void devolverLlave(Reserva r) {
        r.setEstado(new EstadoFinalizada());      // devolución atrasada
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
        // el tiempo ya no cambia este estado: solo la devolución de la llave
    }

    @Override
    public LocalDateTime finDeOcupacion(Reserva r) {
        return LocalDateTime.MAX;   // sin límite: ocupa hasta que devuelvan la llave
    }

    @Override
    public EstadoCasillero.Tipo tipoCasillero() {
        return EstadoCasillero.Tipo.OCUPADO;
    }

    @Override
    public String nombre() {
        return "TIEMPO_CUMPLIDO";
    }
}
