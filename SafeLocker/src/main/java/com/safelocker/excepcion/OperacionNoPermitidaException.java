package com.safelocker.excepcion;

/** La operación no es válida para el estado actual de la reserva (patrón State). */
public class OperacionNoPermitidaException extends NegocioException {
    public OperacionNoPermitidaException(String mensaje) {
        super(mensaje);
    }
}
