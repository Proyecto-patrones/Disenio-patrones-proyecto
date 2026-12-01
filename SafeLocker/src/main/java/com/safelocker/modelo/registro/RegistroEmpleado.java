package com.safelocker.modelo.registro;

import com.safelocker.dao.EmpleadoDAO;
import com.safelocker.excepcion.ValidacionException;
import com.safelocker.modelo.persona.DatosPersona;
import com.safelocker.modelo.persona.Empleado;
import com.safelocker.servicio.ServicioClaves;

/** Creador concreto del Factory Method (como "LogisticaMaritima"): fabrica Empleado (con su contraseña ya con hash). */
public class RegistroEmpleado extends Registro {

    public static final int LARGO_MINIMO_CLAVE = 8;

    private final ServicioClaves claves;

    public RegistroEmpleado(EmpleadoDAO dao, ServicioClaves claves) {
        super(dao);
        this.claves = claves;
    }

    @Override
    public Empleado crearPersona(DatosPersona datos) {
        return new Empleado(0, datos.dni, datos.nombres, datos.apellidos, datos.telefono,
                datos.rol, datos.estado, claves.generarHash(datos.clave));
    }

    @Override
    protected void validarEspecifico(DatosPersona datos, boolean esAlta) {
        boolean escribioClave = !datos.clave.isEmpty();
        if (esAlta && !escribioClave) {
            throw new ValidacionException("La contraseña es obligatoria al registrar un empleado.");
        }
        // Al actualizar, vacío significa "conservar la actual"
        if (escribioClave && datos.clave.length() < LARGO_MINIMO_CLAVE) {
            throw new ValidacionException("La contraseña debe tener mínimo " + LARGO_MINIMO_CLAVE + " caracteres.");
        }
    }
}
