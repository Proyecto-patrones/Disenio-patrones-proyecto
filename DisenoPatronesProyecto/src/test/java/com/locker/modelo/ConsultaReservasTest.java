package com.locker.modelo;

import com.locker.modelo.casillero.Casillero;
import com.locker.modelo.casillero.EstadoCasillero;
import com.locker.modelo.persona.Alumno;
import com.locker.modelo.persona.EstadoPersona;
import com.locker.modelo.reserva.CampoReserva;
import com.locker.modelo.reserva.ConsultaReservas;
import com.locker.modelo.reserva.Reserva;
import com.locker.modelo.reserva.TipoReserva;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConsultaReservasTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 1);

    private Reserva reserva(String codigo, String nombres, String casillero, int hora, int minuto) {
        Alumno alumno = new Alumno(1, codigo, "73456789", nombres, "Pérez", "987654321",
                codigo + "@utp.edu.pe", "Sistemas", EstadoPersona.ACTIVO);
        Casillero c = new Casillero(1, 1, casillero, new EstadoCasillero(EstadoCasillero.Tipo.DISPONIBLE));
        return Reserva.nueva(alumno, c, 1, HOY.atTime(hora, minuto), 1);
    }

    private final Reserva ana = reserva("U24310545", "Ana", "B03", 14, 0);
    private final Reserva alvaro = reserva("U24310656", "Álvaro", "A01", 9, 30);
    private final Reserva carlos = reserva("U25000001", "Carlos", "C07", 12, 0);
    private final List<Reserva> todas = List.of(ana, alvaro, carlos);

    private List<Reserva> consultar(CampoReserva filtro, String texto, CampoReserva orden) {
        return new ConsultaReservas(TipoReserva.PENDIENTES, filtro, texto, orden).aplicarA(todas);
    }

    @Test
    void sin_texto_devuelve_todas_ordenadas_por_hora() {
        assertEquals(List.of(alvaro, carlos, ana), consultar(CampoReserva.ESTUDIANTE, "  ", CampoReserva.HORA));
    }

    @Test
    void ordena_por_estudiante_ignorando_tildes_y_mayusculas() {
        assertEquals(List.of(alvaro, ana, carlos), consultar(CampoReserva.ESTUDIANTE, "", CampoReserva.ESTUDIANTE));
    }

    @Test
    void ordena_por_casillero() {
        assertEquals(List.of(alvaro, ana, carlos), consultar(CampoReserva.ESTUDIANTE, "", CampoReserva.CASILLERO));
    }

    @Test
    void busca_estudiante_por_nombre_sin_importar_tildes_ni_mayusculas() {
        assertEquals(List.of(alvaro), consultar(CampoReserva.ESTUDIANTE, "ALVARO", CampoReserva.HORA));
    }

    @Test
    void busca_estudiante_tambien_por_su_codigo() {
        assertEquals(List.of(carlos), consultar(CampoReserva.ESTUDIANTE, "u25000001", CampoReserva.HORA));
    }

    @Test
    void busca_por_casillero_hora_y_estado() {
        assertEquals(List.of(ana), consultar(CampoReserva.CASILLERO, "b0", CampoReserva.HORA));
        assertEquals(List.of(carlos), consultar(CampoReserva.HORA, "12:00", CampoReserva.HORA));
        assertEquals(3, consultar(CampoReserva.ESTADO, "pendiente", CampoReserva.HORA).size());
        assertTrue(consultar(CampoReserva.ESTADO, "activa", CampoReserva.HORA).isEmpty());
    }

    @Test
    void el_texto_solo_se_busca_en_el_campo_elegido() {
        assertTrue(consultar(CampoReserva.CASILLERO, "Ana", CampoReserva.HORA).isEmpty());
    }

    @Test
    void cada_tipo_muestra_solo_su_estado_y_las_pendientes_solo_las_de_hoy() {
        Reserva manana = reserva("U25000002", "Luis", "D01", 10, 0);
        Reserva deManana = Reserva.nueva(manana.getAlumno(), manana.getCasillero(), 1, HOY.plusDays(1).atTime(10, 0), 1);
        assertTrue(TipoReserva.PENDIENTES.incluye(ana, HOY));
        assertFalse(TipoReserva.PENDIENTES.incluye(deManana, HOY));
        assertFalse(TipoReserva.ACTIVAS.incluye(ana, HOY));

        Reserva activa = reserva("U25000003", "Rosa", "E01", 8, 0);
        activa.entregarLlave();
        assertTrue(TipoReserva.ACTIVAS.incluye(activa, HOY.plusDays(3)));

        activa.cumplirTiempo();
        assertTrue(TipoReserva.ATRASADAS.incluye(activa, HOY.plusDays(9)));
        assertFalse(TipoReserva.ACTIVAS.incluye(activa, HOY));
    }

    @Test
    void por_estado_se_puede_buscar_pero_no_ordenar() {
        assertEquals(List.of(CampoReserva.HORA, CampoReserva.ESTUDIANTE, CampoReserva.CASILLERO), CampoReserva.ordenables());
        assertThrows(IllegalArgumentException.class,
                () -> new ConsultaReservas(TipoReserva.PENDIENTES, CampoReserva.ESTADO, "", CampoReserva.ESTADO));
    }
}
