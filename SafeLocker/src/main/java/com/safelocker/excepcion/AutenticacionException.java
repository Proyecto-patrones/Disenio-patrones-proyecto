package com.safelocker.excepcion;

/** Credenciales inválidas o empleado sin permiso de ingreso. */
public class AutenticacionException extends NegocioException {
    public AutenticacionException(String mensaje) {
        super(mensaje);
    }
}
