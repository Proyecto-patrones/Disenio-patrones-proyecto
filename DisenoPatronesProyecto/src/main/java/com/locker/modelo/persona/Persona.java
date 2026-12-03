package com.locker.modelo.persona;

// Factory Method: producto
public interface Persona {

    String getTipo();

    long getId();

    void setId(long id);

    String getDni();

    String getNombres();

    String getApellidos();

    String getTelefono();

    EstadoPersona getEstado();

    String getNombreCompleto();
}
