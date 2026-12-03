package com.locker.modelo.registro;

import com.locker.dao.EmpleadoDAO;
import com.locker.excepcion.ValidacionException;
import com.locker.modelo.persona.DatosPersona;
import com.locker.modelo.persona.Persona;

// Factory Method: creador (como Logistica). registrar() valida, pide la persona al método fábrica y la guarda
// (igual que planificarEntrega() llama a crearTransporte()).
// Solo se fabrican personal de la universidad que usa el sistema: Empleados y Administradores.
// Los alumnos NO se crean aquí: vienen del padrón simulado de la universidad (base de datos).
public abstract class Registro {

    public static final int LARGO_MINIMO_CLAVE = 8;

    private final EmpleadoDAO dao;

    protected Registro(EmpleadoDAO dao) {
        this.dao = dao;
    }

    // método fábrica: cada creador concreto decide qué clase de persona fabrica
    public abstract Persona crearPersona(DatosPersona datos);

    public Persona registrar(DatosPersona datos) {
        validar(datos, null);
        Persona persona = crearPersona(datos);
        persona.setId(dao.insertar(persona));
        return persona;
    }

    public final void validar(DatosPersona datos, Long idExcluido) {
        datos.dni = datos.dni.trim();
        datos.nombres = datos.nombres.trim();
        datos.apellidos = datos.apellidos.trim();
        datos.telefono = datos.telefono.trim();

        if (!datos.dni.matches("\\d{8}")) {
            throw new ValidacionException("El DNI debe tener exactamente 8 dígitos.");
        }
        if (datos.nombres.isEmpty()) {
            throw new ValidacionException("Los nombres son obligatorios.");
        }
        if (datos.apellidos.isEmpty()) {
            throw new ValidacionException("Los apellidos son obligatorios.");
        }
        if (!datos.telefono.matches("\\d{9}")) {
            throw new ValidacionException("El teléfono debe tener 9 dígitos (solo números).");
        }
        validarClave(datos, idExcluido == null);
        if (dao.existeDni(datos.dni, idExcluido)) {
            throw new ValidacionException("Ya existe una persona registrada con el DNI " + datos.dni + ".");
        }
    }

    private void validarClave(DatosPersona datos, boolean esAlta) {
        boolean escribioClave = !datos.clave.isEmpty();
        if (esAlta && !escribioClave) {
            throw new ValidacionException("La contraseña es obligatoria al registrar un empleado.");
        }
        if (escribioClave && datos.clave.length() < LARGO_MINIMO_CLAVE) {
            throw new ValidacionException("La contraseña debe tener mínimo " + LARGO_MINIMO_CLAVE + " caracteres.");
        }
    }
}
