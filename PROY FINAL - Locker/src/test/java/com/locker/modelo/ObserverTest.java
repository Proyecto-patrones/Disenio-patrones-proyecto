package com.locker.modelo;

import com.locker.correo.EnviadorCorreoSimulado;
import com.locker.falsos.EnviadorCorreoFalso;
import com.locker.falsos.EscuchaEnvioFalsa;
import com.locker.modelo.casillero.Casillero;
import com.locker.modelo.notificacion.NotificadorReservas;
import com.locker.modelo.notificacion.Observador;
import com.locker.modelo.notificacion.ObservadorCorreo;
import com.locker.modelo.persona.Alumno;
import com.locker.modelo.persona.EstadoPersona;
import com.locker.modelo.reserva.Reserva;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// pruebas del Observer (sin red: se usa un enviador falso y un "hilo" que ejecuta en el acto)
class ObserverTest {

    private static final Executor EN_EL_ACTO = Runnable::run;
    private static final String CORREO = "U24310545@utp.edu.pe";

    private Reserva reserva() {
        Alumno alumno = new Alumno(1, "U24310545", "73456789", "Jorge", "Pérez", "987654321",
                CORREO, "Sistemas", EstadoPersona.ACTIVO);
        Casillero casillero = Casillero.modelo(1);
        casillero.setCodigo("C08");
        return Reserva.nueva(alumno, casillero, 1, LocalDateTime.of(2026, 12, 7, 10, 30), 2);
    }

    @Test
    void avisa_a_todos_los_observadores_registrados() {
        List<String> avisos = new ArrayList<>();
        NotificadorReservas notificador = new NotificadorReservas();
        notificador.agregar((alumno, casillero, zona, inicio, dias) -> avisos.add("A"));
        notificador.agregar((alumno, casillero, zona, inicio, dias) -> avisos.add("B"));

        notificador.reservaCreada(reserva(), "Zona 101");

        assertEquals(List.of("A", "B"), avisos);
    }

    @Test
    void el_sujeto_entrega_a_los_observadores_los_datos_de_la_reserva() {
        List<String> recibido = new ArrayList<>();
        NotificadorReservas notificador = new NotificadorReservas();
        notificador.agregar((alumno, casillero, zona, inicio, dias) ->
                recibido.add(alumno + "|" + casillero + "|" + zona + "|" + inicio + "|" + dias));

        notificador.reservaCreada(reserva(), "Zona 101");

        assertEquals(List.of("Jorge Pérez|C08|Zona 101|2026-12-07T10:30|2"), recibido);
    }

    @Test
    void sigue_avisando_si_un_observador_lanza_excepcion() {
        List<String> avisos = new ArrayList<>();
        NotificadorReservas notificador = new NotificadorReservas();
        notificador.agregar((alumno, casillero, zona, inicio, dias) -> avisos.add("antes"));
        notificador.agregar((alumno, casillero, zona, inicio, dias) -> { throw new IllegalStateException("falla a propósito"); });
        notificador.agregar((alumno, casillero, zona, inicio, dias) -> avisos.add("despues"));

        notificador.reservaCreada(reserva(), "Zona 101");

        assertEquals(List.of("antes", "despues"), avisos);
    }

    @Test
    void un_observador_quitado_ya_no_recibe_avisos() {
        List<String> avisos = new ArrayList<>();
        NotificadorReservas notificador = new NotificadorReservas();
        Observador observador = (alumno, casillero, zona, inicio, dias) -> avisos.add("x");
        notificador.agregar(observador);
        notificador.eliminar(observador);

        notificador.reservaCreada(reserva(), "Zona 101");

        assertEquals(0, avisos.size());
    }

    @Test
    void el_observador_correo_llama_al_enviador_con_el_destinatario_y_los_datos_de_la_reserva() {
        EnviadorCorreoFalso enviador = new EnviadorCorreoFalso();
        EscuchaEnvioFalsa escucha = new EscuchaEnvioFalsa();
        NotificadorReservas notificador = new NotificadorReservas();
        notificador.agregar(new ObservadorCorreo(CORREO, enviador, EN_EL_ACTO, escucha));

        notificador.reservaCreada(reserva(), "Zona 101");

        assertEquals(1, enviador.enviados.size());
        EnviadorCorreoFalso.Enviado correo = enviador.enviados.get(0);
        assertEquals(CORREO, correo.destinatario());
        assertTrue(correo.asunto().contains("C08"), correo.asunto());
        String cuerpo = correo.cuerpo();
        assertTrue(cuerpo.contains("Jorge Pérez"), cuerpo);
        assertTrue(cuerpo.contains("C08 (Zona 101)"), cuerpo);
        assertTrue(cuerpo.contains("07/12/2026 10:30"), cuerpo);
        assertTrue(cuerpo.contains("2 días"), cuerpo);
        assertTrue(cuerpo.contains("15 minutos"), cuerpo);
        assertEquals(List.of(CORREO), escucha.enviados);
    }

    @Test
    void el_mensaje_se_arma_antes_de_pasar_al_hilo_de_envio() {
        // un "hilo" que guarda la tarea sin ejecutarla: el mensaje ya debe estar armado
        List<Runnable> pendientes = new ArrayList<>();
        EnviadorCorreoFalso enviador = new EnviadorCorreoFalso();
        NotificadorReservas notificador = new NotificadorReservas();
        notificador.agregar(new ObservadorCorreo(CORREO, enviador, pendientes::add,
                new EscuchaEnvioFalsa()));
        Reserva reserva = reserva();

        notificador.reservaCreada(reserva, "Zona 101");
        reserva.cancelar();                       // la reserva cambia de estado antes de que salga el correo
        pendientes.forEach(Runnable::run);

        assertTrue(enviador.enviados.get(0).cuerpo().contains("Tu reserva fue confirmada"));
    }

    @Test
    void correo_vacio_o_nulo_no_envia_y_se_informa() {
        for (String vacio : new String[]{null, "", "   "}) {
            EnviadorCorreoFalso enviador = new EnviadorCorreoFalso();
            EscuchaEnvioFalsa escucha = new EscuchaEnvioFalsa();
            NotificadorReservas notificador = new NotificadorReservas();
            notificador.agregar(new ObservadorCorreo(vacio, enviador, EN_EL_ACTO, escucha));

            notificador.reservaCreada(reserva(), "Zona 101");

            assertEquals(0, enviador.enviados.size());
            assertEquals(List.of("alumno sin correo registrado"), escucha.fallos);
        }
    }

    @Test
    void si_el_enviador_falla_no_se_rompe_nada_y_se_informa_el_motivo() {
        EscuchaEnvioFalsa escucha = new EscuchaEnvioFalsa();
        NotificadorReservas notificador = new NotificadorReservas();
        notificador.agregar(new ObservadorCorreo(CORREO, new EnviadorCorreoFalso(true), EN_EL_ACTO, escucha));

        notificador.reservaCreada(reserva(), "Zona 101");

        assertEquals(List.of("servidor caído"), escucha.fallos);
        assertEquals(0, escucha.enviados.size());
    }

    @Test
    void el_enviador_simulado_imprime_el_correo_en_consola() {
        java.io.ByteArrayOutputStream salida = new java.io.ByteArrayOutputStream();
        java.io.PrintStream original = System.out;
        System.setOut(new java.io.PrintStream(salida, true));
        try {
            new EnviadorCorreoSimulado().enviar(CORREO, "Asunto", "Cuerpo");
        } finally {
            System.setOut(original);
        }
        assertTrue(salida.toString().contains("[Correo simulado a " + CORREO + "]"), salida.toString());
    }
}
