package com.locker.controlador;

import com.locker.modelo.reserva.Reserva;
import com.locker.servicio.ReservaFacade;
import com.locker.vista.Mensajes;
import com.locker.vista.PanelRecibirLlave;

import javax.swing.Timer;
import java.time.LocalDateTime;

public class ControladorRecepcion implements ControladorModulo {

    private final PanelRecibirLlave vista;
    private final ReservaFacade facade;
    private final Timer reloj = new Timer(1000, e -> refrescarTiempo());
    private Reserva reservaActual;

    public ControladorRecepcion(PanelRecibirLlave vista, ReservaFacade facade) {
        this.vista = vista;
        this.facade = facade;
        vista.setAlBuscar(this::buscar);
        vista.setAlRecibir(this::recibir);
    }

    @Override
    public void alMostrar() {
        reloj.stop();
        reservaActual = null;
        vista.limpiar();
    }

    public void detener() {
        reloj.stop();
    }

    private void buscar() {
        Mensajes.proteger(vista, () -> {
            reservaActual = facade.consultarReservaVigente(vista.getCodigo());
            vista.mostrarReserva(FichasReserva.de(reservaActual, facade));
            refrescarTiempo();
            reloj.start();
        });
    }

    private void refrescarTiempo() {
        if (reservaActual != null) {
            vista.mostrarTiempo(reservaActual.tiempoRestante(LocalDateTime.now()));
        }
    }

    private void recibir() {
        if (reservaActual == null) {
            return;
        }
        Mensajes.proteger(vista, () -> {
            Reserva cerrada = facade.liberarCasillero(reservaActual.getAlumno().getCodigoEstudiante());
            reloj.stop();
            reservaActual = null;
            vista.mostrarDevuelta(FichasReserva.de(cerrada, facade));
            Mensajes.informar(vista, "Llave recibida. La reserva quedó "
                    + cerrada.getEstado().nombre().replace('_', ' ') + ".");
        });
    }
}
