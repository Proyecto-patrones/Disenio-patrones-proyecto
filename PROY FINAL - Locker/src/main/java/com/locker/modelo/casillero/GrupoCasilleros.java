package com.locker.modelo.casillero;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Composite: compuesto (como Carpeta). Guarda hijos de tipo componente y suma sus resultados
public abstract class GrupoCasilleros implements ComponenteCasillero {

    private final String nombre;
    private final List<ComponenteCasillero> hijos = new ArrayList<>();  // composición

    protected GrupoCasilleros(String nombre) {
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
            total += hijo.contarTotal();   // recursión: no importa si es Casillero o grupo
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
        System.out.println(sangria + "[" + etiqueta() + "] " + nombre
                + " (" + contarDisponibles() + " de " + contarTotal() + " disponibles)");
        for (ComponenteCasillero hijo : hijos) {
            hijo.mostrar(sangria + " ");
        }
    }

    protected abstract String etiqueta();
}
