package com.locker.modelo.casillero;

import java.util.List;

// Composite: grupo de casilleros
public class Zona extends GrupoCasilleros {

    private final long id;
    private final long sedeId;
    private final int filas;
    private final int columnas;

    public Zona(long id, long sedeId, String nombre, int filas, int columnas) {
        super(nombre);
        this.id = id;
        this.sedeId = sedeId;
        this.filas = filas;
        this.columnas = columnas;
    }

    public List<Casillero> getCasilleros() {
        return getHijos().stream().map(h -> (Casillero) h).toList();
    }

    public long getId() { return id; }
    public long getSedeId() { return sedeId; }
    public int getFilas() { return filas; }
    public int getColumnas() { return columnas; }

    @Override
    protected String etiqueta() { return "ZONA"; }

    @Override
    public String toString() { return getNombre(); }
}
