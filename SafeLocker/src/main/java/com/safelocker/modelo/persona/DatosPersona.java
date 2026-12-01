package com.safelocker.modelo.persona;

/**
 * Datos crudos que llegan del formulario (todo texto). El Registro los valida
 * y recién entonces crea la Persona.
 */
public class DatosPersona {
    public String codigoEstudiante = "";
    public String dni = "";
    public String nombres = "";
    public String apellidos = "";
    public String telefono = "";
    public String correo = "";
    public String carrera = "";
    public String clave = "";
    public Rol rol = Rol.EMPLEADO;
    public EstadoPersona estado = EstadoPersona.ACTIVO;
}
