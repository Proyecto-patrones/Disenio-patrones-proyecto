package com.locker.correo;

// No envía nada: imprime el correo en consola. Se usa en pruebas y cuando mail.activo es false
public class EnviadorCorreoSimulado implements EnviadorCorreo {

    @Override
    public void enviar(String destinatario, String asunto, String cuerpo) {
        System.out.printf("[Correo simulado a %s] %s%n%s%n", destinatario, asunto, cuerpo);
    }
}
