package com.safelocker.excepcion;

/**
 * Falla técnica al hablar con la base de datos. Envuelve a SQLException para que
 * ninguna capa superior dependa de JDBC; la vista solo muestra un mensaje claro.
 */
public class AccesoDatosException extends RuntimeException {
    public AccesoDatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
