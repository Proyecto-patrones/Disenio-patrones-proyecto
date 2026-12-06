package com.locker.modelo.persona;

// Factory Method: producto concreto
public class Administrador extends Empleado {

    public Administrador(long id, String dni, String nombres, String apellidos, String telefono,
                         EstadoPersona estado, String claveHash) {
        super(id, dni, nombres, apellidos, telefono, Rol.ADMINISTRADOR, estado, claveHash);
    }
}
