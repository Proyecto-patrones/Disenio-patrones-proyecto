package com.safelocker.modelo.notificacion;

import com.safelocker.modelo.reserva.Reserva;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * SUJETO concreto del Observer (como "Producto" del ejemplo del profesor): guarda la última
 * reserva creada y avisa a todos los observadores. Si un observador falla, los demás igual
 * se enteran y la reserva no se pierde.
 */
public class NotificadorReservas implements Sujeto {

    private static final Logger LOG = Logger.getLogger(NotificadorReservas.class.getName());

    private final List<Observador> observadores = new ArrayList<>();
    private Reserva ultimaReserva;

    @Override
    public void agregar(Observador o) {
        observadores.add(o);
    }

    @Override
    public void eliminar(Observador o) {
        observadores.remove(o);
    }

    @Override
    public void notificar() {
        for (Observador o : new ArrayList<>(observadores)) {
            try {
                o.actualizar(ultimaReserva);
            } catch (RuntimeException e) {
                LOG.log(Level.WARNING, "Un observador falló al recibir la reserva; se continúa con los demás.", e);
            }
        }
    }

    /** Cambio de estado del sujeto (como setPrecio): guarda la reserva y avisa a todos. */
    public void reservaCreada(Reserva reserva) {
        this.ultimaReserva = reserva;
        notificar();
    }
}
