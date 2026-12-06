package com.locker.correo;

// Lo único que el resto del sistema sabe del envío de correos (la lógica no depende de Jakarta Mail)
public interface EnviadorCorreo {

    void enviar(String destinatario, String asunto, String cuerpo) throws CorreoException;
}
