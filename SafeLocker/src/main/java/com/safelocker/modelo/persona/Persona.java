package com.safelocker.modelo.persona;

/** Producto del Factory Method (como "Transporte" del ejemplo del profesor): lo que crean los Registros. */
public interface Persona {

    /** Valor de la columna persona.tipo ("ALUMNO" o "EMPLEADO"). */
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
