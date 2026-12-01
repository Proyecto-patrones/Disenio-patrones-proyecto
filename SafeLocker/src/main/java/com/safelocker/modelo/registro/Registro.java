package com.safelocker.modelo.registro;

import com.safelocker.dao.PersonaDAO;
import com.safelocker.excepcion.ValidacionException;
import com.safelocker.modelo.persona.DatosPersona;
import com.safelocker.modelo.persona.Persona;

/**
 * Creador abstracto del Factory Method (equivale a "Logistica" del ejemplo del profesor).
 * <ul>
 *   <li>{@link #crearPersona} es el método fábrica abstracto (como crearTransporte()).</li>
 *   <li>{@link #registrar} es el método plantilla (como planificarEntrega()): valida, usa el
 *       método fábrica y guarda, sin conocer ninguna clase concreta.</li>
 * </ul>
 */
public abstract class Registro {

    private final PersonaDAO dao;

    protected Registro(PersonaDAO dao) {
        this.dao = dao;
    }

    // Método a implementar (método fábrica)
    public abstract Persona crearPersona(DatosPersona datos);

    /** Validaciones propias de cada tipo (correo para alumnos, contraseña para empleados). */
    protected abstract void validarEspecifico(DatosPersona datos, boolean esAlta);

    /** Método plantilla: validar, crear con el método fábrica y guardar. */
    public Persona registrar(DatosPersona datos) {
        validar(datos, null);
        Persona persona = crearPersona(datos);
        persona.setId(dao.insertar(persona));
        return persona;
    }

    /**
     * Validaciones comunes (DRY): también las reutiliza "Actualizar" de Administración.
     * @param idExcluido id de la persona que se actualiza (null si es un alta).
     */
    public final void validar(DatosPersona datos, Long idExcluido) {
        datos.dni = datos.dni.trim();
        datos.nombres = datos.nombres.trim();
        datos.apellidos = datos.apellidos.trim();
        datos.telefono = datos.telefono.trim();
        datos.correo = datos.correo.trim();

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
        validarEspecifico(datos, idExcluido == null);
        if (dao.existeDni(datos.dni, idExcluido)) {
            throw new ValidacionException("Ya existe una persona registrada con el DNI " + datos.dni + ".");
        }
    }
}
