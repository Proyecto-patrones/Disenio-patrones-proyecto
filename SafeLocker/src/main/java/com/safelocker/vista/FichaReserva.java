package com.safelocker.vista;

/** Datos ya formateados de una reserva para mostrarlos en las pantallas Entregar y Recibir. */
public record FichaReserva(String alumno, String codigo, String casillero,
                           String fecha, String hora, String estado) {
}
