package com.locker.controlador;

import com.locker.modelo.reserva.Reserva;
import com.locker.servicio.ReservaFacade;
import com.locker.vista.FichaReserva;
import com.locker.vista.componentes.SelectorFecha;

import java.time.format.DateTimeFormatter;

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
                duracion(reserva.getDias()),
                reserva.getEstado().nombre());
    }

    static String duracion(int dias) {
        return dias + (dias == 1 ? " día" : " días");
    }
}
