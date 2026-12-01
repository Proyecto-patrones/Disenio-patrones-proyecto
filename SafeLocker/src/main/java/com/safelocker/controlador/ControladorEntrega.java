package com.safelocker.controlador;

import com.safelocker.modelo.reserva.Reserva;
import com.safelocker.servicio.ReservaFacade;
import com.safelocker.vista.Mensajes;
import com.safelocker.vista.PanelEntregarLlave;

/** Entregar Llave: PENDIENTE → ACTIVA, o cancelar la reserva. Las reglas las impone el State. */
public class ControladorEntrega implements ControladorModulo {

    private final PanelEntregarLlave vista;
    private final ReservaFacade facade;
    private String codigoActual;

    public ControladorEntrega(PanelEntregarLlave vista, ReservaFacade facade) {
        this.vista = vista;
        this.facade = facade;
        vista.setAlBuscar(this::buscar);
        vista.setAlEntregar(this::entregar);
        vista.setAlCancelar(this::cancelar);
    }

    @Override
    public void alMostrar() {
        codigoActual = null;
        vista.limpiar();
    }

    private void buscar() {
        Mensajes.proteger(vista, () -> {
            Reserva reserva = facade.consultarReservaVigente(vista.getCodigo());
            codigoActual = reserva.getAlumno().getCodigoEstudiante();
            vista.mostrarReserva(FichasReserva.de(reserva, facade));
        });
    }

    private void entregar() {
        Mensajes.proteger(vista, () -> {
            Reserva reserva = facade.ocuparCasillero(codigoActual);
            vista.mostrarReserva(FichasReserva.de(reserva, facade));
            Mensajes.informar(vista, "Llave entregada. La reserva ahora está ACTIVA.");
        });
    }

    private void cancelar() {
        if (!Mensajes.confirmar(vista, "¿Seguro que deseas cancelar esta reserva?")) {
            return;
        }
        Mensajes.proteger(vista, () -> {
            Reserva reserva = facade.cancelarReserva(codigoActual);
            vista.mostrarReserva(FichasReserva.de(reserva, facade));
            Mensajes.informar(vista, "La reserva fue cancelada.");
        });
    }
}
