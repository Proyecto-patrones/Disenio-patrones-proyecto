package com.locker.modelo.notificacion;

import com.locker.modelo.reserva.Reserva;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

// Observer: sujeto concreto, avisa a sus observadores cuando se crea una reserva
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

    public void reservaCreada(Reserva reserva) {
        this.ultimaReserva = reserva;
        notificar();
    }
}
