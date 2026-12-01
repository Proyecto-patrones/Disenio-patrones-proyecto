package com.safelocker.modelo.notificacion;

/** Interfaz Sujeto del patrón Observer (igual que "Sujeto" del ejemplo del profesor). */
public interface Sujeto {

    void agregar(Observador o);     // suscribirse

    void eliminar(Observador o);    // desuscribirse

    void notificar();               // avisar a todos
}
