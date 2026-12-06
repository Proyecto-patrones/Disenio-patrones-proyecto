package com.locker.modelo.registro;

import com.locker.dao.EmpleadoDAO;
import com.locker.modelo.persona.Administrador;
import com.locker.modelo.persona.DatosPersona;
import com.locker.servicio.ServicioClaves;

// Factory Method: fábrica de administradores (creador concreto)
public class RegistroAdministrador extends Registro {

    private final ServicioClaves claves;

    public RegistroAdministrador(EmpleadoDAO dao, ServicioClaves claves) {
        super(dao);
        this.claves = claves;
    }

    @Override
    public Administrador crearPersona(DatosPersona datos) {
        return new Administrador(0, datos.dni, datos.nombres, datos.apellidos, datos.telefono,
                datos.estado, claves.generarHash(datos.clave));
    }
}
