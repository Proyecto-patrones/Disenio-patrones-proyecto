package com.safelocker.modelo.casillero;

import java.util.List;

/** Composite intermedio: una zona (bloque) es un grupo de casilleros con su distribución. */
public class Zona extends GrupoCasilleros {

    private final long id;
    private final long lugarId;
    private final int filas;
    private final int columnas;

    public Zona(long id, long lugarId, String nombre, int filas, int columnas) {
        super(nombre);
        this.id = id;
        this.lugarId = lugarId;
        this.filas = filas;
        this.columnas = columnas;
    }

    /** Los hijos de una zona son siempre casilleros. */
    public List<Casillero> getCasilleros() {
        return getHijos().stream().map(c -> (Casillero) c).toList();
    }

    public long getId() { return id; }
    public long getLugarId() { return lugarId; }
    public int getFilas() { return filas; }
    public int getColumnas() { return columnas; }

    @Override
    public String toString() { return getNombre(); }
}
