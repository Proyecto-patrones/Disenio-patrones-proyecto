package com.safelocker.modelo.casillero;

/**
 * Componente del Composite (como "ElementoSistema" del ejemplo del profesor): lo implementan
 * por igual un casillero individual (hoja) y un grupo de casilleros (zona o lugar).
 */
public interface ComponenteCasillero {

    String getNombre();

    int contarTotal();

    int contarDisponibles();
}
