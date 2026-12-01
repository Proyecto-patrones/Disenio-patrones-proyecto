package com.safelocker.modelo.casillero;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * COMPUESTO del Composite (como "Carpeta"): guarda componentes hijos (que pueden ser hojas u
 * otros grupos) y delega el conteo en ellos de forma recursiva. Zona y Lugar lo reutilizan.
 */
public class GrupoCasilleros implements ComponenteCasillero {

    private final String nombre;
    private final List<ComponenteCasillero> hijos = new ArrayList<>();   // composición

    public GrupoCasilleros(String nombre) {
        this.nombre = nombre;
    }

    public void agregar(ComponenteCasillero componente) {
        hijos.add(componente);
    }

    public void eliminar(ComponenteCasillero componente) {
        hijos.remove(componente);
    }

    public List<ComponenteCasillero> getHijos() {
        return Collections.unmodifiableList(hijos);
    }

    @Override
    public String getNombre() {
        return nombre;
    }

    @Override
    public int contarTotal() {
        int total = 0;
        for (ComponenteCasillero hijo : hijos) {
            total += hijo.contarTotal();      // recursión: no importa si es Casillero o Zona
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
}
