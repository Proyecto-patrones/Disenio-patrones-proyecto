package com.locker.modelo.notificacion;

import com.locker.modelo.reserva.Reserva;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

// Observer: sujeto concreto (el "Producto" del ejemplo del profesor).
// Guarda los datos de la última reserva creada y avisa a sus observadores
public class NotificadorReservas implements Sujeto {

    private static final Logger LOG = Logger.getLogger(NotificadorReservas.class.getName());

    private String alumno;
    private String casillero;
    private String zona;
    private LocalDateTime inicio;
    private int dias;
    private final List<Observador> observadores = new ArrayList<>();

    @Override // suscribir
    public void agregar(Observador o) {
        observadores.add(o);
    }

    @Override // desuscribir
    public void eliminar(Observador o) {
        observadores.remove(o);
    }

    @Override
    public void notificar() {
        for (Observador o : new ArrayList<>(observadores)) {
            try {
                o.actualizar(alumno, casillero, zona, inicio, dias);
            } catch (RuntimeException e) {
                // un observador que falla no debe impedir que los demás reciban el aviso
                LOG.log(Level.WARNING, "Un observador falló al recibir la reserva; se continúa con los demás.", e);
            }
        }
    }

    // equivalente a setPrecio(): cambia el estado del sujeto y avisa a todos
    public void reservaCreada(Reserva reserva, String nombreZona) {
        alumno = reserva.getAlumno().getNombreCompleto();
        casillero = reserva.getCasillero().getCodigo();
        zona = nombreZona;
        inicio = reserva.getInicio();
        dias = reserva.getDias();
        notificar();
    }
}
