package com.locker.modelo.notificacion;

// Avisa a la pantalla cómo terminó el envío del correo.
// Se llama desde el hilo de envío: quien la implemente debe pasar a la interfaz con SwingUtilities.invokeLater
public interface EscuchaEnvio {

    // para quien no necesita enterarse (por ejemplo, en pruebas)
    EscuchaEnvio NINGUNA = new EscuchaEnvio() {
        @Override
        public void enviado(String destinatario) {
        }

        @Override
        public void fallo(String destinatario, String motivo) {
        }
    };

    void enviado(String destinatario);

    void fallo(String destinatario, String motivo);
}
