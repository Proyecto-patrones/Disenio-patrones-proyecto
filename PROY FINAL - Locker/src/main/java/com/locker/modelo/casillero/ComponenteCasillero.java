package com.locker.modelo.casillero;

// Composite: componente (como ElementoSistema). Lo implementan Casillero (hoja), Zona y Sede (compuestos)
public interface ComponenteCasillero {

    String getNombre();

    int contarTotal();

    int contarDisponibles();

    void mostrar(String sangria);
}
