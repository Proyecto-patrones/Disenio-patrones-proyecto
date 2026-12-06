package com.locker.servicio;

import java.util.List;

public class Paginador<T> {

    private final List<T> elementos;
    private final int tamanoPagina;

    public Paginador(List<T> elementos, int tamanoPagina) {
        if (tamanoPagina < 1) {
            throw new IllegalArgumentException("El tamaño de página debe ser al menos 1.");
        }
        this.elementos = List.copyOf(elementos);
        this.tamanoPagina = tamanoPagina;
    }

    public int totalPaginas() {
        return Math.max(1, (elementos.size() + tamanoPagina - 1) / tamanoPagina);
    }

    public int ajustar(int pagina) {
        return Math.min(Math.max(pagina, 1), totalPaginas());
    }

    public List<T> pagina(int pagina) {
        int desde = (ajustar(pagina) - 1) * tamanoPagina;
        return elementos.subList(desde, Math.min(desde + tamanoPagina, elementos.size()));
    }

    public int primerIndice(int pagina) {
        return (ajustar(pagina) - 1) * tamanoPagina;
    }
}
