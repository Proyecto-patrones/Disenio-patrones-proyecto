package com.locker.modelo.reserva;

import java.time.LocalDate;

public enum TipoReserva {

    PENDIENTES("Pendientes", "Reservas Pendientes del Día", "PENDIENTE", true),
    ACTIVAS("Activas", "Reservas Activas", "ACTIVA", false),
    ATRASADAS("Atrasadas", "Reservas Atrasadas", "TIEMPO_CUMPLIDO", false);

    private final String etiqueta;
    private final String titulo;
    private final String estado;
    private final boolean soloDelDia;

    TipoReserva(String etiqueta, String titulo, String estado, boolean soloDelDia) {
        this.etiqueta = etiqueta;
        this.titulo = titulo;
        this.estado = estado;
        this.soloDelDia = soloDelDia;
    }

    public String estado() {
        return estado;
    }

    public String titulo() {
        return titulo;
    }

    public boolean soloDelDia() {
        return soloDelDia;
    }

    public boolean incluye(Reserva reserva, LocalDate hoy) {
        return reserva.getEstado().nombre().equals(estado) && (!soloDelDia || reserva.getFecha().equals(hoy));
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
