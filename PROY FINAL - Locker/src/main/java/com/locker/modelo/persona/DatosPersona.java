package com.locker.modelo.persona;

// Datos que llegan del formulario para fabricar un empleado o un administrador
public class DatosPersona {

    public String dni = "";
    public String nombres = "";
    public String apellidos = "";
    public String telefono = "";
    public String clave = "";
    public Rol rol = Rol.EMPLEADO;
    public EstadoPersona estado = EstadoPersona.ACTIVO;
}
