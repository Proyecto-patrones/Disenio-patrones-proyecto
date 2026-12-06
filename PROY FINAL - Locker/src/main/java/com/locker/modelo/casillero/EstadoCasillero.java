package com.locker.modelo.casillero;

public class EstadoCasillero {

    public enum Tipo { DISPONIBLE, PENDIENTE, OCUPADO, ATRASADO }

    private Tipo tipo;

    public EstadoCasillero(Tipo tipo) {
        this.tipo = tipo;
    }

    public Tipo getTipo() { return tipo; }
    public void setTipo(Tipo tipo) { this.tipo = tipo; }

    public EstadoCasillero copiar() {
        return new EstadoCasillero(tipo);
    }
}
