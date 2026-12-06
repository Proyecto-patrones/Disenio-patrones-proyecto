package com.locker.modelo.registro;

import com.locker.dao.EmpleadoDAO;
import com.locker.modelo.persona.DatosPersona;
import com.locker.modelo.persona.Empleado;
import com.locker.modelo.persona.Rol;
import com.locker.servicio.ServicioClaves;

// Factory Method: fábrica de empleados (creador concreto)
public class RegistroEmpleado extends Registro {

    private final ServicioClaves claves;

    public RegistroEmpleado(EmpleadoDAO dao, ServicioClaves claves) {
        super(dao);
        this.claves = claves;
    }

    @Override
    public Empleado crearPersona(DatosPersona datos) {
        return new Empleado(0, datos.dni, datos.nombres, datos.apellidos, datos.telefono,
                Rol.EMPLEADO, datos.estado, claves.generarHash(datos.clave));
    }
}
