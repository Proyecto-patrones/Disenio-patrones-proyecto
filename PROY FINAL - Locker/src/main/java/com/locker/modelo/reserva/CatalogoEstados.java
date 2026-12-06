package com.locker.modelo.reserva;

import com.locker.excepcion.NegocioException;

import java.util.Map;
import java.util.function.Supplier;

public final class CatalogoEstados {

    private static final Map<String, Supplier<EstadoReserva>> ESTADOS = Map.of(
            "PENDIENTE", EstadoPendiente::new,
            "ACTIVA", EstadoActiva::new,
            "TIEMPO_CUMPLIDO", EstadoTiempoCumplido::new,
            "FINALIZADA", EstadoFinalizada::new,
            "CANCELADA", EstadoCancelada::new);

    private CatalogoEstados() {
    }

    public static EstadoReserva desdeNombre(String nombre) {
        Supplier<EstadoReserva> fabrica = ESTADOS.get(nombre);
        if (fabrica == null) {
            throw new NegocioException("Estado de reserva desconocido: " + nombre);
        }
        return fabrica.get();
    }
}
