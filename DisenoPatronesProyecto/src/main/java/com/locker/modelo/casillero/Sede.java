package com.locker.modelo.casillero;

import java.util.List;
import java.util.Optional;

// Composite: grupo de zonas
public class Sede extends GrupoCasilleros {

    private final long id;

    public Sede(long id, String nombre) {
        super(nombre);
        this.id = id;
    }

    public long getId() { return id; }

    public List<Zona> getZonas() {
        return getHijos().stream().map(h -> (Zona) h).toList();
    }

    public Optional<Zona> buscarZona(long idZona) {
        return getZonas().stream().filter(z -> z.getId() == idZona).findFirst();
    }

    @Override
    protected String etiqueta() { return "SEDE"; }

    @Override
    public String toString() { return getNombre(); }
}
