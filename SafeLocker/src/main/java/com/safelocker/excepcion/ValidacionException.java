package com.safelocker.excepcion;

/** Un dato ingresado no cumple las reglas de validación (DNI, teléfono, correo, etc.). */
public class ValidacionException extends NegocioException {
    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
