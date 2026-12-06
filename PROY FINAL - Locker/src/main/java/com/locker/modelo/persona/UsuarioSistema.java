package com.locker.modelo.persona;

// Lo que tienen en común los productos que fabrica Registro (Empleado y Administrador):
// son Persona y además entran al sistema con DNI y clave. Alumno no la implementa
public interface UsuarioSistema extends Persona {

    Rol getRol();

    boolean esAdministrador();

    String getClaveHash();

    void setClaveHash(String claveHash);
}
