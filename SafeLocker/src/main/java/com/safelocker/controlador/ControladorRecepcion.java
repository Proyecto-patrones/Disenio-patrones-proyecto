package com.safelocker.controlador;

import com.safelocker.modelo.reserva.Reserva;
import com.safelocker.servicio.ReservaFacade;
import com.safelocker.vista.Mensajes;
import com.safelocker.vista.PanelRecibirLlave;

import javax.swing.Timer;
import java.time.LocalDateTime;

/**
 * Recibir Llave: ACTIVA o TIEMPO_CUMPLIDO → FINALIZADA. Mientras hay una reserva cargada
 * actualiza cada segundo el tiempo restante (o RESERVA FUERA DEL LÍMITE si ya venció).
 */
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

    /** Detiene el reloj al cerrar sesión. */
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
            Reserva finalizada = facade.liberarCasillero(reservaActual.getAlumno().getCodigoEstudiante());
            reloj.stop();
            reservaActual = null;
            vista.mostrarFinalizada(FichasReserva.de(finalizada, facade));
            Mensajes.informar(vista, "Llave recibida. La reserva quedó FINALIZADA.");
        });
    }
}
