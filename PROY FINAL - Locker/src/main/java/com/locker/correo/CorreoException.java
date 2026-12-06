package com.locker.correo;

// Falla al enviar un correo. El mensaje se muestra tal cual a la persona, por eso es corto y en español
public class CorreoException extends RuntimeException {

    public CorreoException(String mensaje) {
        super(mensaje);
    }

    public CorreoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
