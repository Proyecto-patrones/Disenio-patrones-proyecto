package com.locker.modelo.reserva;

import java.util.List;

public record ConsultaReservas(TipoReserva tipo, CampoReserva campoFiltro, String texto, CampoReserva orden) {

    public ConsultaReservas {
        if (!orden.esOrdenable()) {
            throw new IllegalArgumentException("No se puede ordenar por " + orden + ".");
        }
        texto = texto == null ? "" : texto.trim();
    }

    public List<Reserva> aplicarA(List<Reserva> reservas) {
        return reservas.stream()
                .filter(r -> texto.isEmpty() || campoFiltro.coincide(r, texto))
                .sorted(orden.orden())
                .toList();
    }
}
