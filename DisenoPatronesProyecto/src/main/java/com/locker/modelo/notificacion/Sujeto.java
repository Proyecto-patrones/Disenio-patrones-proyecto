package com.locker.modelo.notificacion;

// Observer: sujeto
public interface Sujeto {

    void agregar(Observador o);

    void eliminar(Observador o);

    void notificar();
}
