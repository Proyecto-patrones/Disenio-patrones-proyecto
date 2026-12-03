package com.locker.modelo;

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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// pruebas del Observer
class ObserverTest {

    private Reserva reserva() {
        Alumno alumno = new Alumno(1, "U24310545", "73456789", "Jorge", "Pérez", "987654321",
                "U24310545@utp.edu.pe", "Sistemas", EstadoPersona.ACTIVO);
        return Reserva.nueva(alumno, Casillero.modelo(1), 1, LocalDateTime.now().plusDays(1), 1);
    }

    @Test
    void avisa_a_todos_los_observadores_registrados() {
        List<String> avisos = new ArrayList<>();
        NotificadorReservas notificador = new NotificadorReservas();
        notificador.agregar(r -> avisos.add("A"));
        notificador.agregar(r -> avisos.add("B"));

        notificador.reservaCreada(reserva());

        assertEquals(List.of("A", "B"), avisos);
    }

    @Test
    void sigue_avisando_si_un_observador_lanza_excepcion() {
        List<String> avisos = new ArrayList<>();
        NotificadorReservas notificador = new NotificadorReservas();
        notificador.agregar(r -> avisos.add("antes"));
        notificador.agregar(r -> { throw new IllegalStateException("falla a propósito"); });
        notificador.agregar(r -> avisos.add("despues"));

        notificador.reservaCreada(reserva());

        assertEquals(List.of("antes", "despues"), avisos);
    }

    @Test
    void el_observador_correo_envia_el_correo_simulado_a_la_cuenta_del_estudiante() {
        java.io.ByteArrayOutputStream salida = new java.io.ByteArrayOutputStream();
        java.io.PrintStream original = System.out;
        System.setOut(new java.io.PrintStream(salida, true));
        try {
            NotificadorReservas notificador = new NotificadorReservas();
            notificador.agregar(new ObservadorCorreo("U24310545@utp.edu.pe"));
            notificador.reservaCreada(reserva());
        } finally {
            System.setOut(original);
        }
        String texto = salida.toString();
        assertTrue(texto.contains("[Correo a U24310545@utp.edu.pe]"), texto);
        assertTrue(texto.contains("PENDIENTE"), texto);
    }

    @Test
    void un_observador_quitado_ya_no_recibe_avisos() {
        List<String> avisos = new ArrayList<>();
        NotificadorReservas notificador = new NotificadorReservas();
        Observador observador = r -> avisos.add("x");
        notificador.agregar(observador);
        notificador.eliminar(observador);

        notificador.reservaCreada(reserva());

        assertEquals(0, avisos.size());
    }
}
