package com.safelocker.modelo.casillero;

/**
 * Situación de un casillero en la franja horaria consultada.
 * Es un objeto mutable propio de cada casillero: por eso el clon del Prototype
 * recibe una copia y cambiar el estado de uno no afecta al otro.
 */
public class EstadoCasillero {

    public enum Tipo { DISPONIBLE, PENDIENTE, OCUPADO }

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
