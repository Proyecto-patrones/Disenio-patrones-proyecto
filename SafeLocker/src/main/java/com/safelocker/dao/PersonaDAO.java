package com.safelocker.dao;

import com.safelocker.modelo.persona.Persona;

/** Acceso a datos común a alumnos y empleados (solo el DAO escribe SQL). */
public interface PersonaDAO {

    /** Inserta la persona y devuelve el id generado. */
    long insertar(Persona persona);

    /**
     * Indica si ya existe alguien con ese DNI (incluye eliminados lógicos).
     * @param idExcluido id que se ignora (al actualizar a sí mismo); null si es un alta.
     */
    boolean existeDni(String dni, Long idExcluido);
}
