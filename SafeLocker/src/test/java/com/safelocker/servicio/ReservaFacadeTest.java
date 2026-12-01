package com.safelocker.servicio;

import com.safelocker.excepcion.NegocioException;
import com.safelocker.excepcion.OperacionNoPermitidaException;
import com.safelocker.falsos.AlumnoDAOEnMemoria;
import com.safelocker.falsos.CasilleroDAOEnMemoria;
import com.safelocker.falsos.ReservaDAOEnMemoria;
import com.safelocker.falsos.UbicacionDAOEnMemoria;
import com.safelocker.modelo.casillero.Casillero;
import com.safelocker.modelo.casillero.EstadoCasillero;
import com.safelocker.modelo.casillero.Lugar;
import com.safelocker.modelo.notificacion.NotificadorReservas;
import com.safelocker.modelo.persona.Alumno;
import com.safelocker.modelo.persona.EstadoPersona;
import com.safelocker.modelo.reserva.Reserva;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Ciclo completo de la fachada con DAO falsos (sin base de datos ni correo). */
class ReservaFacadeTest {

    private AlumnoDAOEnMemoria alumnos;
    private CasilleroDAOEnMemoria casilleros;
    private ReservaDAOEnMemoria reservas;
    private final List<Reserva> avisadas = new ArrayList<>();
    private ReservaFacade facade;

    @BeforeEach
    void preparar() {
        alumnos = new AlumnoDAOEnMemoria();
        casilleros = new CasilleroDAOEnMemoria();
        reservas = new ReservaDAOEnMemoria();
        UbicacionDAOEnMemoria ubicacion = new UbicacionDAOEnMemoria();
        new InicializadorCasilleros(ubicacion, casilleros).crearSiFaltan();
        alumnos.insertar(alumno("U24310545", "73456789", "Jorge"));
        alumnos.insertar(alumno("U24310656", "71234567", "Juan"));
        NotificadorReservas notificador = new NotificadorReservas();
        notificador.agregar(avisadas::add);
        facade = new ReservaFacade(alumnos, casilleros, reservas, ubicacion, notificador);
    }

    private Alumno alumno(String codigo, String dni, String nombre) {
        return new Alumno(0, codigo, dni, nombre, "Pérez", "987654321", codigo + "@utp.edu.pe", "Sistemas", EstadoPersona.ACTIVO);
    }

    private LocalDateTime manana() {
        return LocalDateTime.now().plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0);
    }

    @Test
    void se_crean_los_295_casilleros_de_la_universidad() {
        assertEquals(115, casilleros.contarPorZona(1));
        assertEquals(95, casilleros.contarPorZona(2));
        assertEquals(85, casilleros.contarPorZona(3));
    }

    @Test
    void reservar_crea_reserva_pendiente_y_avisa_a_los_observadores() {
        Reserva r = facade.reservarCasillero("U24310545", "C08", 1, manana(), 1, 1);
        assertEquals("PENDIENTE", r.getEstado().nombre());
        assertEquals(1, avisadas.size());
    }

    @Test
    void solo_se_permite_una_reserva_vigente_por_alumno() {
        facade.reservarCasillero("U24310545", "C08", 1, manana(), 1, 1);
        assertThrows(NegocioException.class, () -> facade.reservarCasillero("U24310545", "C09", 1, manana(), 1, 1));
    }

    @Test
    void no_se_puede_reservar_un_casillero_ocupado_en_la_misma_franja() {
        facade.reservarCasillero("U24310545", "C08", 1, manana(), 1, 1);
        assertThrows(NegocioException.class, () -> facade.reservarCasillero("U24310656", "C08", 1, manana().plusHours(5), 1, 1));
    }

    @Test
    void el_mismo_casillero_si_se_puede_reservar_en_una_franja_posterior() {
        facade.reservarCasillero("U24310545", "C08", 1, manana(), 1, 1);
        Reserva otra = facade.reservarCasillero("U24310656", "C08", 1, manana().plusDays(1), 1, 1);
        assertEquals("PENDIENTE", otra.getEstado().nombre());
    }

    @Test
    void el_mapa_marca_el_casillero_pendiente_y_los_demas_disponibles() {
        facade.reservarCasillero("U24310545", "C08", 1, manana(), 1, 1);
        Lugar lugar = facade.consultarLugarDeZona(1, manana(), 1);
        assertEquals(115, lugar.contarTotal());
        assertEquals(114, lugar.buscarZona(1).orElseThrow().contarDisponibles());
        Casillero c08 = lugar.buscarZona(1).orElseThrow().getCasilleros().stream()
                .filter(c -> c.getCodigo().equals("C08")).findFirst().orElseThrow();
        assertEquals(EstadoCasillero.Tipo.PENDIENTE, c08.getEstado().getTipo());
    }

    @Test
    void no_se_puede_reservar_en_el_pasado() {
        assertThrows(NegocioException.class,
                () -> facade.reservarCasillero("U24310545", "C08", 1, LocalDateTime.now().minusDays(1), 1, 1));
    }

    @Test
    void se_puede_reservar_hoy_y_hasta_2_dias_despues_pero_no_el_tercer_dia() {
        LocalDateTime pasado = LocalDateTime.now().plusDays(2).withHour(23).withMinute(0);
        assertEquals("PENDIENTE", facade.reservarCasillero("U24310545", "C08", 1, pasado, 1, 1).getEstado().nombre());
        LocalDateTime tercerDia = LocalDateTime.now().plusDays(3).withHour(8).withMinute(0);
        assertThrows(NegocioException.class,
                () -> facade.reservarCasillero("U24310656", "C09", 1, tercerDia, 1, 1));
    }

    @Test
    void la_duracion_solo_puede_ser_de_1_a_4_dias() {
        assertThrows(NegocioException.class, () -> facade.reservarCasillero("U24310545", "C08", 1, manana(), 0, 1));
        assertThrows(NegocioException.class, () -> facade.reservarCasillero("U24310545", "C08", 1, manana(), 5, 1));
        for (int d = 1; d <= 4; d++) {
            String alumno = d % 2 == 0 ? "U24310545" : "U24310656";
            facade.reservarCasillero(alumno, "C1" + d, 1, manana(), d, 1);
            assertEquals(d, reservas.buscarVigentePorAlumno(alumno).orElseThrow().getDias());
            facade.cancelarReserva(alumno);
        }
    }

    @Test
    void una_reserva_de_4_dias_ocupa_el_casillero_los_dias_siguientes() {
        facade.reservarCasillero("U24310545", "C08", 1, manana(), 4, 1);
        // 3 días después de mañana sigue dentro de la reserva de 4 días
        assertThrows(NegocioException.class,
                () -> facade.reservarCasillero("U24310656", "C08", 1, manana().plusDays(1), 1, 1));
        // en cambio, una reserva de 1 día habría liberado el casillero al día siguiente
    }

    @Test
    void cancelar_libera_al_alumno_para_reservar_de_nuevo() {
        facade.reservarCasillero("U24310545", "C08", 1, manana(), 1, 1);
        assertEquals("CANCELADA", facade.cancelarReserva("U24310545").getEstado().nombre());
        assertEquals("PENDIENTE", facade.reservarCasillero("U24310545", "C09", 1, manana(), 1, 1).getEstado().nombre());
    }

    @Test
    void entregar_la_llave_antes_del_dia_de_la_reserva_no_se_permite() {
        facade.reservarCasillero("U24310545", "C08", 1, manana(), 1, 1);
        assertThrows(NegocioException.class, () -> facade.ocuparCasillero("U24310545"));
    }

    @Test
    void ciclo_entregar_y_recibir_la_llave_el_mismo_dia() {
        LocalDateTime hoy = LocalDateTime.now().truncatedTo(java.time.temporal.ChronoUnit.MINUTES);
        facade.reservarCasillero("U24310545", "C08", 1, hoy, 1, 1);

        assertEquals("ACTIVA", facade.ocuparCasillero("U24310545").getEstado().nombre());
        assertEquals(EstadoCasillero.Tipo.OCUPADO, casilleros.guardado(1, "C08").getEstado().getTipo());
        assertThrows(OperacionNoPermitidaException.class, () -> facade.ocuparCasillero("U24310545"));

        assertEquals("FINALIZADA", facade.liberarCasillero("U24310545").getEstado().nombre());
        assertEquals(EstadoCasillero.Tipo.DISPONIBLE, casilleros.guardado(1, "C08").getEstado().getTipo());
    }

    @Test
    void la_reserva_no_recogida_en_15_minutos_se_cancela_sola() {
        Alumno jorge = alumnos.buscarPorCodigo("U24310545").orElseThrow();
        Casillero casillero = casilleros.buscarPorCodigo(1, "A01").orElseThrow();
        Reserva vieja = Reserva.nueva(jorge, casillero, 1, LocalDateTime.now().minusMinutes(20), 1);
        reservas.insertar(vieja);

        facade.actualizarVencimientos();

        assertEquals("CANCELADA", vieja.getEstado().nombre());
        assertEquals(0, facade.contarPendientes());
    }

    @Test
    void la_reserva_activa_que_cumple_su_plazo_pasa_a_tiempo_cumplido_y_sigue_ocupando() {
        Alumno jorge = alumnos.buscarPorCodigo("U24310545").orElseThrow();
        Casillero casillero = casilleros.buscarPorCodigo(1, "A01").orElseThrow();
        Reserva vieja = Reserva.nueva(jorge, casillero, 1, LocalDateTime.now().minusDays(2), 1);
        vieja.entregarLlave();
        reservas.insertar(vieja);

        facade.actualizarVencimientos();

        assertEquals("TIEMPO_CUMPLIDO", vieja.getEstado().nombre());
        assertEquals(1, facade.contarAtrasadas());
        // El casillero A01 sigue ocupado aunque pase el plazo: la llave no volvió
        Lugar lugar = facade.consultarLugarDeZona(1, manana(), 1);
        Casillero a01 = lugar.buscarZona(1).orElseThrow().getCasilleros().get(0);
        assertEquals(EstadoCasillero.Tipo.OCUPADO, a01.getEstado().getTipo());
        // y recibir la llave atrasada la finaliza
        assertEquals("FINALIZADA", facade.liberarCasillero("U24310545").getEstado().nombre());
    }

    @Test
    void alumno_inexistente_o_codigo_mal_formado_dan_mensaje_claro() {
        assertThrows(NegocioException.class, () -> facade.buscarAlumno("U99999999"));
        assertThrows(NegocioException.class, () -> facade.buscarAlumno("abc"));
    }
}
