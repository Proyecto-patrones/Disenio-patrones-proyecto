package com.locker.modelo.persona;

// Factory Method: producto concreto (como Barco: implementa el producto, no hereda de otro producto)
public class Administrador extends PersonaBase implements UsuarioSistema {

    private String claveHash;

    public Administrador(long id, String dni, String nombres, String apellidos, String telefono,
                         EstadoPersona estado, String claveHash) {
        super(id, dni, nombres, apellidos, telefono, estado);
        this.claveHash = claveHash;
    }

    @Override
    public String getTipo() { return "ADMINISTRADOR"; }

    @Override
    public Rol getRol() { return Rol.ADMINISTRADOR; }

    @Override
    public boolean esAdministrador() { return true; }

    @Override
    public String getClaveHash() { return claveHash; }

    @Override
    public void setClaveHash(String claveHash) { this.claveHash = claveHash; }
}
