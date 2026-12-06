package com.locker.modelo.notificacion;

// Observer: sujeto
public interface Sujeto {

    void agregar(Observador o);    // suscribirse

    void eliminar(Observador o);   // desuscribirse

    void notificar();              // avisar a todos
}
