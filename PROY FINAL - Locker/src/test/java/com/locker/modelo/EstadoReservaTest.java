package com.locker.modelo;

import com.locker.excepcion.OperacionNoPermitidaException;
import com.locker.modelo.casillero.Casillero;
import com.locker.modelo.persona.Alumno;
import com.locker.modelo.persona.EstadoPersona;
import com.locker.modelo.reserva.Reserva;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// pruebas del State
class EstadoReservaTest {

    private static final LocalDateTime INICIO = LocalDateTime.of(2026, 12, 1, 10, 0);

    private Reserva nueva() {
        Alumno alumno = new Alumno(1, "U24310545", "73456789", "Jorge", "Pérez", "987654321",
                "U24310545@utp.edu.pe", "Sistemas", EstadoPersona.ACTIVO);
        return Reserva.nueva(alumno, Casillero.modelo(1), 1, INICIO, 1);
    }

    private Reserva activa() {
        Reserva r = nueva();
        r.entregarLlave();
        return r;
    }

    private Reserva tiempoCumplido() {
        Reserva r = activa();
        r.cumplirTiempo();
        return r;
    }

    private Reserva finalizada() {
        Reserva r = activa();
        r.devolverLlave(INICIO.plusHours(1));
        return r;
    }

    private Reserva cancelada() {
        Reserva r = nueva();
        r.cancelar();
        return r;
    }

    @Test
    void toda_reserva_nueva_empieza_pendiente() {
        assertEquals("PENDIENTE", nueva().getEstado().nombre());
    }

    @Test
    void pendiente_entregar_llave_pasa_a_activa() {
        assertEquals("ACTIVA", activa().getEstado().nombre());
    }

    @Test
    void pendiente_cancelar_pasa_a_cancelada() {
        assertEquals("CANCELADA", cancelada().getEstado().nombre());
    }

    @Test
    void pendiente_sin_recoger_pasa_a_cancelada() {
        Reserva r = nueva();
        r.expirarRecojo();
        assertEquals("CANCELADA", r.getEstado().nombre());
    }

    @Test
    void activa_devolver_llave_pasa_a_finalizada() {
        assertEquals("FINALIZADA", finalizada().getEstado().nombre());
    }

    @Test
    void activa_cumplir_tiempo_pasa_a_tiempo_cumplido() {
        assertEquals("TIEMPO_CUMPLIDO", tiempoCumplido().getEstado().nombre());
    }

    @Test
    void activa_devolver_la_llave_antes_de_la_hora_reservada_cancela_la_reserva() {
        Reserva r = activa();
        r.devolverLlave(INICIO.minusMinutes(5));
        assertEquals("CANCELADA", r.getEstado().nombre());
    }

    @Test
    void tiempo_cumplido_devolver_llave_pasa_a_finalizada() {
        Reserva r = tiempoCumplido();
        r.devolverLlave(r.getFin().plusHours(1));
        assertEquals("FINALIZADA", r.getEstado().nombre());
    }

    private static void devolver(Reserva r) {
        r.devolverLlave(INICIO.plusHours(1));
    }

    private void assertRechaza(Reserva reserva, Consumer<Reserva> operacion) {
        String antes = reserva.getEstado().nombre();
        assertThrows(OperacionNoPermitidaException.class, () -> operacion.accept(reserva));
        assertEquals(antes, reserva.getEstado().nombre(), "un rechazo no debe cambiar el estado");
    }

    @Test
    void pendiente_rechaza_devolver_y_cumplir_tiempo() {
        assertRechaza(nueva(), EstadoReservaTest::devolver);
        assertRechaza(nueva(), Reserva::cumplirTiempo);
    }

    @Test
    void activa_rechaza_entregar_cancelar_y_no_recogida() {
        assertRechaza(activa(), Reserva::entregarLlave);
        assertRechaza(activa(), Reserva::cancelar);
        assertRechaza(activa(), Reserva::expirarRecojo);
    }

    @Test
    void tiempo_cumplido_rechaza_todo_salvo_devolver() {
        assertRechaza(tiempoCumplido(), Reserva::entregarLlave);
        assertRechaza(tiempoCumplido(), Reserva::cancelar);
        assertRechaza(tiempoCumplido(), Reserva::cumplirTiempo);
        assertRechaza(tiempoCumplido(), Reserva::expirarRecojo);
    }

    @Test
    void estados_finales_rechazan_toda_operacion() {
        List<java.util.function.Supplier<Reserva>> finales = List.of(this::finalizada, this::cancelada);
        List<Consumer<Reserva>> operaciones = List.of(Reserva::entregarLlave, EstadoReservaTest::devolver,
                Reserva::cancelar, Reserva::cumplirTiempo, Reserva::expirarRecojo);
        for (java.util.function.Supplier<Reserva> fabrica : finales) {
            for (Consumer<Reserva> operacion : operaciones) {
                assertRechaza(fabrica.get(), operacion);
            }
        }
    }

    @Test
    void pendiente_se_cancela_pasados_15_minutos_sin_recoger() {
        Reserva r = nueva();
        r.actualizarPorTiempo(INICIO.plusMinutes(15));
        assertEquals("PENDIENTE", r.getEstado().nombre());
        r.actualizarPorTiempo(INICIO.plusMinutes(16));
        assertEquals("CANCELADA", r.getEstado().nombre());
    }

    @Test
    void activa_pasa_a_tiempo_cumplido_al_terminar_el_plazo() {
        Reserva r = activa();
        r.actualizarPorTiempo(r.getFin().minusMinutes(1));
        assertEquals("ACTIVA", r.getEstado().nombre());
        r.actualizarPorTiempo(r.getFin());
        assertEquals("TIEMPO_CUMPLIDO", r.getEstado().nombre());
    }

    @Test
    void el_tiempo_no_cambia_estados_finales_ni_tiempo_cumplido() {
        Reserva r = tiempoCumplido();
        r.actualizarPorTiempo(INICIO.plusDays(30));
        assertEquals("TIEMPO_CUMPLIDO", r.getEstado().nombre());
    }
}
