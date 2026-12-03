package com.locker.modelo.notificacion;

import com.locker.modelo.reserva.Reserva;

// Observer: observador
public interface Observador {

    void actualizar(Reserva reserva);
}
