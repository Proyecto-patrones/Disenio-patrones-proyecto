package com.locker.modelo.casillero;

// Composite: componente (como ElementoSistema)
public interface ComponenteCasillero {

    String getNombre();

    int contarTotal();

    int contarDisponibles();

    void mostrar(String sangria);
}
