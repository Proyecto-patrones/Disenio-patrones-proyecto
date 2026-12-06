package com.locker.servicio;

import com.locker.servicio.InicializadorCasilleros;
import com.locker.servicio.ReservaFacade;
import com.locker.excepcion.NegocioException;
import com.locker.excepcion.OperacionNoPermitidaException;
import com.locker.falsos.AlumnoDAOEnMemoria;
import com.locker.falsos.CasilleroDAOEnMemoria;
import com.locker.falsos.EnviadorCorreoFalso;
import com.locker.falsos.EscuchaEnvioFalsa;
import com.locker.falsos.ReservaDAOEnMemoria;
import com.locker.falsos.UbicacionDAOEnMemoria;
import com.locker.modelo.casillero.Casillero;
import com.locker.modelo.casillero.EstadoCasillero;
import com.locker.modelo.casillero.Sede;
import com.locker.modelo.notificacion.NotificadorReservas;
import com.locker.modelo.persona.Alumno;
import com.locker.modelo.persona.EstadoPersona;
import com.locker.modelo.reserva.CampoReserva;
import com.locker.modelo.reserva.ConsultaReservas;
import com.locker.modelo.reserva.Reserva;
import com.locker.modelo.reserva.TipoReserva;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// pruebas del Facade con DAO en memoria
class ReservaFacadeTest {

    private AlumnoDAOEnMemoria alumnos;
    private CasilleroDAOEnMemoria casilleros;
    private ReservaDAOEnMemoria reservas;
    private final List<String> avisadas = new ArrayList<>();
    private EnviadorCorreoFalso enviador;
    private EscuchaEnvioFalsa escucha;
    private ReservaFacade facade;

    @BeforeEach
    void preparar() {
        alumnos = new AlumnoDAOEnMemoria();
        casilleros = new CasilleroDAOEnMemoria();
        reservas = new ReservaDAOEnMemoria();
        UbicacionDAOEnMemoria ubicacion = new UbicacionDAOEnMemoria();
        new InicializadorCasilleros(ubicacion, casilleros).crearSiFaltan();
        alumnos.agregar(alumno("U24310545", "73456789", "Jorge"));
        alumnos.agregar(alumno("U24310656", "71234567", "Juan"));
        NotificadorReservas notificador = new NotificadorReservas();
        notificador.agregar((alumno, casillero, zona, inicio, dias) -> avisadas.add(alumno));
        enviador = new EnviadorCorreoFalso();
        escucha = new EscuchaEnvioFalsa();
        // el "hilo de envío" de las pruebas ejecuta en el acto, sin hilos reales ni red
        facade = new ReservaFacade(alumnos, casilleros, reservas, ubicacion, notificador, enviador, Runnable::run);
        facade.setEscuchaEnvio(escucha);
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
    void cada_estudiante_recibe_su_propio_correo_con_sus_datos() {
        facade.reservarCasillero("U24310545", "C08", 1, manana(), 1, 1);
        facade.reservarCasillero("U24310656", "C09", 1, manana(), 2, 1);

        assertEquals(2, enviador.enviados.size());
        EnviadorCorreoFalso.Enviado jorge = enviador.enviados.get(0);
        assertEquals("U24310545@utp.edu.pe", jorge.destinatario());
        assertTrue(jorge.cuerpo().contains("Jorge Pérez"), jorge.cuerpo());
        assertTrue(jorge.cuerpo().contains("C08 (Zona 101)"), jorge.cuerpo());
        EnviadorCorreoFalso.Enviado juan = enviador.enviados.get(1);
        assertEquals("U24310656@utp.edu.pe", juan.destinatario());
        assertTrue(juan.cuerpo().contains("Juan Pérez"), juan.cuerpo());
        assertTrue(juan.cuerpo().contains("2 días"), juan.cuerpo());
        assertEquals(List.of("U24310545@utp.edu.pe", "U24310656@utp.edu.pe"), escucha.enviados);
    }

    @Test
    void si_el_correo_falla_la_reserva_igual_queda_registrada_y_se_informa() {
        ReservaFacade conFallo = new ReservaFacade(alumnos, casilleros, reservas, new UbicacionDAOEnMemoria(),
                new NotificadorReservas(), new EnviadorCorreoFalso(true), Runnable::run);
        conFallo.setEscuchaEnvio(escucha);

        Reserva r = conFallo.reservarCasillero("U24310545", "C08", 1, manana(), 1, 1);

        assertEquals("PENDIENTE", r.getEstado().nombre());
        assertEquals(1, reservas.buscarVigentePorAlumno("U24310545").stream().count());
        assertEquals(List.of("servidor caído"), escucha.fallos);
    }

    @Test
    void alumno_sin_correo_reserva_sin_enviar_y_se_informa() {
        alumnos.agregar(new Alumno(0, "U24310777", "70000001", "Ana", "Ruiz", "987654321", null, "Sistemas", EstadoPersona.ACTIVO));

        facade.reservarCasillero("U24310777", "C10", 1, manana(), 1, 1);

        assertEquals(0, enviador.enviados.size());
        assertEquals(List.of("alumno sin correo registrado"), escucha.fallos);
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
        Sede sede = facade.consultarSedeDeZona(1, manana(), 1);
        assertEquals(295, sede.contarTotal());
        assertEquals(294, sede.contarDisponibles());
        assertEquals(114, sede.buscarZona(1).orElseThrow().contarDisponibles());
        Casillero c08 = sede.buscarZona(1).orElseThrow().getCasilleros().stream()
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

        assertThrows(NegocioException.class,
                () -> facade.reservarCasillero("U24310656", "C08", 1, manana().plusDays(1), 1, 1));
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

        Sede sede = facade.consultarSedeDeZona(1, manana(), 1);
        Casillero a01 = sede.buscarZona(1).orElseThrow().getCasilleros().get(0);
        assertEquals(EstadoCasillero.Tipo.ATRASADO, a01.getEstado().getTipo());
        assertThrows(NegocioException.class,
                () -> facade.reservarCasillero("U24310656", "A01", 1, manana(), 1, 1));

        assertEquals("FINALIZADA", facade.liberarCasillero("U24310545").getEstado().nombre());
    }

    @Test
    void alumno_inexistente_o_codigo_mal_formado_dan_mensaje_claro() {
        assertThrows(NegocioException.class, () -> facade.buscarAlumno("U99999999"));
        assertThrows(NegocioException.class, () -> facade.buscarAlumno("abc"));
    }

    @Test
    void el_listado_de_inicio_separa_pendientes_de_hoy_activas_y_atrasadas() {
        LocalDateTime hoy = LocalDateTime.now().truncatedTo(java.time.temporal.ChronoUnit.MINUTES);
        facade.reservarCasillero("U24310545", "C08", 1, hoy, 1, 1);
        facade.reservarCasillero("U24310656", "C09", 1, manana(), 1, 1);

        ConsultaReservas pendientes = new ConsultaReservas(TipoReserva.PENDIENTES, CampoReserva.ESTUDIANTE, "", CampoReserva.HORA);
        assertEquals(1, facade.listarReservas(pendientes).size());
        assertEquals("U24310545", facade.listarReservas(pendientes).get(0).getAlumno().getCodigoEstudiante());

        facade.ocuparCasillero("U24310545");
        assertEquals(0, facade.listarReservas(pendientes).size());
        ConsultaReservas activas = new ConsultaReservas(TipoReserva.ACTIVAS, CampoReserva.CASILLERO, "c08", CampoReserva.HORA);
        assertEquals(1, facade.listarReservas(activas).size());
        assertEquals(0, facade.listarReservas(new ConsultaReservas(TipoReserva.ATRASADAS, CampoReserva.ESTUDIANTE, "", CampoReserva.HORA)).size());
    }

    @Test
    void el_mapa_pinta_atrasado_apenas_vence_el_plazo_sin_esperar_al_reloj() {
        Alumno jorge = alumnos.buscarPorCodigo("U24310545").orElseThrow();
        Casillero a01 = casilleros.buscarPorCodigo(1, "A01").orElseThrow();
        Reserva vencida = Reserva.nueva(jorge, a01, 1, LocalDateTime.now().minusDays(3), 1);
        vencida.entregarLlave();
        reservas.insertar(vencida);

        Sede sede = facade.consultarSedeDeZona(1, manana(), 1);

        assertEquals("TIEMPO_CUMPLIDO", vencida.getEstado().nombre());
        assertEquals(EstadoCasillero.Tipo.ATRASADO,
                sede.buscarZona(1).orElseThrow().getCasilleros().get(0).getEstado().getTipo());
    }
}
