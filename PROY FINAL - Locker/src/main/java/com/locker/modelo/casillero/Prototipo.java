package com.locker.modelo.casillero;

// Prototype: interfaz del prototipo. Todo objeto que se pueda copiar declara clone()
public interface Prototipo<T extends Prototipo<T>> {

    T clone();
}
