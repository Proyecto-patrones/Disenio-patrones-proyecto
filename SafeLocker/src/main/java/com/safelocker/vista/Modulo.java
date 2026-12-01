package com.safelocker.vista;

/** Módulos del menú lateral. */
public enum Modulo {
    INICIO("Inicio"),
    RESERVAR("Reservar"),
    ENTREGAR_LLAVE("Entregar Llave"),
    RECIBIR_LLAVE("Recibir Llave"),
    ADMINISTRACION("Administración");

    private final String titulo;

    Modulo(String titulo) {
        this.titulo = titulo;
    }

    public String getTitulo() {
        return titulo;
    }
}
