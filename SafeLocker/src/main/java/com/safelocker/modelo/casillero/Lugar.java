package com.safelocker.modelo.casillero;

import java.util.List;
import java.util.Optional;

/** Composite raíz: un lugar de la universidad es un grupo de zonas. */
public class Lugar extends GrupoCasilleros {

    private final long id;

    public Lugar(long id, String nombre) {
        super(nombre);
        this.id = id;
    }

    public long getId() { return id; }

    /** Los hijos de un lugar son siempre zonas. */
    public List<Zona> getZonas() {
        return getHijos().stream().map(z -> (Zona) z).toList();
    }

    public Optional<Zona> buscarZona(long idZona) {
        return getZonas().stream().filter(z -> z.getId() == idZona).findFirst();
    }
}
