package com.safelocker.dao;

import com.safelocker.modelo.persona.Alumno;

import java.util.Optional;

public interface AlumnoDAO extends PersonaDAO {

    /** Busca en el padrón de estudiantes por código UTP (p. ej. U24310545). */
    Optional<Alumno> buscarPorCodigo(String codigoEstudiante);
}
