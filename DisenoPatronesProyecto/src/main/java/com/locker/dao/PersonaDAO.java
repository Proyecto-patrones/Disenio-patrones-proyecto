package com.locker.dao;

import com.locker.modelo.persona.Persona;

public interface PersonaDAO {

    long insertar(Persona persona);

    boolean existeDni(String dni, Long idExcluido);
}
