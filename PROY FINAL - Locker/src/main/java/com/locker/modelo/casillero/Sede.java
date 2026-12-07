package com.locker.modelo.casillero;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Composite: compuesto (como Carpeta). Implementa ComponenteCasillero directamente.
// Guarda hijos de tipo componente (sus Zonas) y suma sus resultados
public class Sede implements ComponenteCasillero {

    private final long id;
    private final String nombre;
    private final List<ComponenteCasillero> hijos = new ArrayList<>();  // composición

    public Sede(long id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public void agregar(ComponenteCasillero componente) {
        hijos.add(componente);
    } // add(Component)

    public void eliminar(ComponenteCasillero componente) {
        hijos.remove(componente);
    } // remove(Component)

    public long getId() { return id; }

    public List<Zona> getZonas() {
        return hijos.stream().map(h -> (Zona) h).toList();
    }

    public Optional<Zona> buscarZona(long idZona) {
        return getZonas().stream().filter(z -> z.getId() == idZona).findFirst();
    }

    @Override
    public String getNombre() {
        return nombre;
    }

    @Override
    public int contarTotal() {
        int total = 0;
        for (ComponenteCasillero hijo : hijos) {
            total += hijo.contarTotal();   // recursión: no importa si es Zona o Casillero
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
        System.out.println(sangria + "[SEDE] " + nombre
                + " (" + contarDisponibles() + " de " + contarTotal() + " disponibles)");
        for (ComponenteCasillero hijo : hijos) {
            hijo.mostrar(sangria + " ");
        }
    }

    @Override
    public String toString() { return nombre; }
}
