package com.locker.modelo.notificacion;

import java.time.LocalDateTime;

// Observer: observador. El sujeto le entrega los datos que cambiaron;
// el observador no conoce la clase Reserva (igual que ClienteEmail no conoce a Producto)
public interface Observador {

    // lo que el sujeto llamará cuando se cree una reserva
    void actualizar(String alumno, String casillero, String zona, LocalDateTime inicio, int dias);
}
