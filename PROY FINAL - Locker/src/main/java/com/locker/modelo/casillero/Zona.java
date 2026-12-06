package com.locker.modelo.casillero;

import java.util.ArrayList;
import java.util.List;

// Composite: compuesto (como Carpeta). Implementa ComponenteCasillero directamente.
// Guarda hijos de tipo componente (sus Casilleros) y suma sus resultados
public class Zona implements ComponenteCasillero {

    private final long id;
    private final long sedeId;
    private final String nombre;
    private final int filas;
    private final int columnas;
    private final List<ComponenteCasillero> hijos = new ArrayList<>();  // composición

    public Zona(long id, long sedeId, String nombre, int filas, int columnas) {
        this.id = id;
        this.sedeId = sedeId;
        this.nombre = nombre;
        this.filas = filas;
        this.columnas = columnas;
    }

    public void agregar(ComponenteCasillero componente) {
        hijos.add(componente);
    } // add(Component)

    public void eliminar(ComponenteCasillero componente) {
        hijos.remove(componente);
    } // remove(Component)

    public List<Casillero> getCasilleros() {
        return hijos.stream().map(h -> (Casillero) h).toList();
    }

    public long getId() { return id; }
    public long getSedeId() { return sedeId; }
    public int getFilas() { return filas; }
    public int getColumnas() { return columnas; }

    @Override
    public String getNombre() {
        return nombre;
    }

    @Override
    public int contarTotal() {
        int total = 0;
        for (ComponenteCasillero hijo : hijos) {
            total += hijo.contarTotal();   // recursión: no importa si es Casillero u otro componente
        }
        return total;
    }

    @Override
    public int contarDisponibles() {
        int total = 0;
        for (ComponenteCasillero hijo : hijos) {
            total += hijo.contarDisponibles();
        }
        return total;
    }

    @Override
    public void mostrar(String sangria) {
        System.out.println(sangria + "[ZONA] " + nombre
                + " (" + contarDisponibles() + " de " + contarTotal() + " disponibles)");
        for (ComponenteCasillero hijo : hijos) {
            hijo.mostrar(sangria + " ");
        }
    }

    @Override
    public String toString() { return nombre; }
}
