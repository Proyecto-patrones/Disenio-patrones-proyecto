package com.locker.excepcion;

public class OperacionNoPermitidaException extends NegocioException {

    public OperacionNoPermitidaException(String mensaje) {
        super(mensaje);
    }
}
