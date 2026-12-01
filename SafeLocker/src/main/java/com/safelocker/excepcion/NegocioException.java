package com.safelocker.excepcion;

/**
 * Error de regla de negocio cuyo mensaje (en español) se muestra tal cual al usuario.
 * Es la base de las demás excepciones del dominio.
 */
public class NegocioException extends RuntimeException {
    public NegocioException(String mensaje) {
        super(mensaje);
    }
}
