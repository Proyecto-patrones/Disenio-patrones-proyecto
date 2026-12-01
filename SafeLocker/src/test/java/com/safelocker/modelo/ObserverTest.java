package com.safelocker.modelo;

import com.safelocker.modelo.casillero.Casillero;
import com.safelocker.modelo.notificacion.NotificadorReservas;
import com.safelocker.modelo.notificacion.Observador;
import com.safelocker.modelo.persona.Alumno;
import com.safelocker.modelo.persona.EstadoPersona;
import com.safelocker.modelo.reserva.Reserva;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Evidencia del Observer: el notificador avisa a todos y tolera que uno falle. */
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
