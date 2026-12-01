package com.safelocker.modelo.notificacion;

import com.safelocker.modelo.reserva.Reserva;

/** Interfaz Observador del patrón Observer: lo que el sujeto llama cuando se crea una reserva. */
public interface Observador {

    void actualizar(Reserva reserva);
}
