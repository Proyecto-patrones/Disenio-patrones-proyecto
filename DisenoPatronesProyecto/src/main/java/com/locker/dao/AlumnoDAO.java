package com.locker.dao;

import com.locker.modelo.persona.Alumno;

import java.util.Optional;

// Los alumnos solo se consultan: vienen del padrón simulado de la universidad
public interface AlumnoDAO {

    Optional<Alumno> buscarPorCodigo(String codigoEstudiante);
}
