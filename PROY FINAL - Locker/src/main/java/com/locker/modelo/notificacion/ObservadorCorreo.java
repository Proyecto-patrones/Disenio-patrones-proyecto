package com.locker.modelo.notificacion;

import com.locker.correo.CorreoException;
import com.locker.correo.EnviadorCorreo;
import com.locker.modelo.reserva.Reserva;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.logging.Logger;

// Observer: observador concreto (el "ClienteEmail" del profesor).
// Es el estudiante que reservó: arma su correo y lo entrega al hilo de envío
public class ObservadorCorreo implements Observador {

    private static final Logger LOG = Logger.getLogger(ObservadorCorreo.class.getName());
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final String correo;
    private final EnviadorCorreo enviador;
    private final Executor hiloDeEnvio;
    private final EscuchaEnvio escucha;

    public ObservadorCorreo(String correo, EnviadorCorreo enviador, Executor hiloDeEnvio, EscuchaEnvio escucha) {
        this.correo = correo;
        this.enviador = enviador;
        this.hiloDeEnvio = hiloDeEnvio;
        this.escucha = escucha;
    }

    @Override
    public void actualizar(String alumno, String casillero, String zona, LocalDateTime inicio, int dias) {
        if (correo == null || correo.isBlank()) {
            escucha.fallo(correo, "alumno sin correo registrado");
            return;
        }
        // el mensaje se arma aquí mismo, antes de pasar al hilo de envío
        String asunto = "Locker: RESERVA CONFIRMADA DEL CASILLERO " + casillero;
        String cuerpo = armarCuerpo(alumno, casillero, zona, inicio, dias);
        try {
            hiloDeEnvio.execute(() -> enviar(asunto, cuerpo));
        } catch (RejectedExecutionException e) {
            escucha.fallo(correo, "el envío de correos no está disponible");
        }
    }

    private String armarCuerpo(String alumno, String casillero, String zona, LocalDateTime inicio, int dias) {
        return """
                Hola %s,

                Tu reserva fue confirmada.

                Casillero: %s (%s)
                Inicio: %s
                Duración: %d %s (hasta el %s)

                Tienes %d minutos desde la hora de inicio para recoger tu llave.
                Si no la recoges en ese tiempo, la reserva será cancelada.

                Locker
                """.formatted(alumno, casillero, zona, inicio.format(FECHA_HORA),
                dias, dias == 1 ? "día" : "días", inicio.plusDays(dias).format(FECHA_HORA),
                Reserva.TIEMPO_RECOJO.toMinutes());
    }

    // se ejecuta en el hilo de envío
    private void enviar(String asunto, String cuerpo) {
        String motivo = null;
        try {
            enviador.enviar(correo, asunto, cuerpo);
        } catch (CorreoException e) {
            motivo = e.getMessage();
        } catch (RuntimeException e) {
            motivo = "error inesperado";
        }
        if (motivo == null) {
            escucha.enviado(correo);
        } else {
            LOG.warning("No se pudo enviar el correo: " + motivo);
            escucha.fallo(correo, motivo);
        }
    }
}
