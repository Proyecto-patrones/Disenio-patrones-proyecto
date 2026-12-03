package com.locker.modelo.persona;

// Factory Method: producto concreto
public class Empleado extends PersonaBase {

    private final Rol rol;
    private String claveHash;

    public Empleado(long id, String dni, String nombres, String apellidos, String telefono,
                    Rol rol, EstadoPersona estado, String claveHash) {
        super(id, dni, nombres, apellidos, telefono, estado);
        this.rol = rol;
        this.claveHash = claveHash;
    }

    @Override
    public String getTipo() { return "EMPLEADO"; }

    public boolean esAdministrador() { return rol == Rol.ADMINISTRADOR; }

    public Rol getRol() { return rol; }
    public String getClaveHash() { return claveHash; }
    public void setClaveHash(String claveHash) { this.claveHash = claveHash; }
}
