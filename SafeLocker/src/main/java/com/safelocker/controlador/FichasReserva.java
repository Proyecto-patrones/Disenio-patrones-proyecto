package com.safelocker.controlador;

import com.safelocker.modelo.reserva.Reserva;
import com.safelocker.servicio.ReservaFacade;
import com.safelocker.vista.FichaReserva;
import com.safelocker.vista.componentes.SelectorFecha;

import java.time.format.DateTimeFormatter;

/** Convierte una Reserva del modelo en los textos que muestran las pantallas (una sola vez: DRY). */
final class FichasReserva {

    static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private FichasReserva() {
    }

    static FichaReserva de(Reserva reserva, ReservaFacade facade) {
        String zona = facade.nombreZona(reserva.getCasillero().getZonaId());
        return new FichaReserva(
                reserva.getAlumno().getNombreCompleto(),
                reserva.getAlumno().getCodigoEstudiante(),
                reserva.getCasillero().getCodigo() + " (" + zona + ")",
                reserva.getFecha().format(SelectorFecha.FORMATO),
                reserva.getInicio().format(HORA),
                reserva.getEstado().nombre());
    }
}
