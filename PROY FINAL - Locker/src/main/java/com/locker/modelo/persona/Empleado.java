package com.locker.modelo.persona;

// Factory Method: producto concreto (como Camion: implementa el producto, no hereda de otro producto)
public class Empleado extends PersonaBase implements UsuarioSistema {

    private String claveHash;

    public Empleado(long id, String dni, String nombres, String apellidos, String telefono,
                    EstadoPersona estado, String claveHash) {
        super(id, dni, nombres, apellidos, telefono, estado);
        this.claveHash = claveHash;
    }

    @Override
    public String getTipo() { return "EMPLEADO"; }

    @Override
    public Rol getRol() { return Rol.EMPLEADO; }

    @Override
    public boolean esAdministrador() { return false; }

    @Override
    public String getClaveHash() { return claveHash; }

    @Override
    public void setClaveHash(String claveHash) { this.claveHash = claveHash; }
}
