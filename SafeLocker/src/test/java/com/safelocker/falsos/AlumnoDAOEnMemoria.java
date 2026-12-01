package com.safelocker.falsos;

import com.safelocker.modelo.persona.Persona;
import com.safelocker.dao.AlumnoDAO;
import com.safelocker.modelo.persona.Alumno;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AlumnoDAOEnMemoria implements AlumnoDAO {

    private final List<Alumno> alumnos = new ArrayList<>();
    private long siguienteId = 1;

    @Override
    public long insertar(Persona persona) {
        Alumno alumno = (Alumno) persona;
        alumno.setId(siguienteId++);
        alumnos.add(alumno);
        return alumno.getId();
    }

    @Override
    public boolean existeDni(String dni, Long idExcluido) {
        return alumnos.stream().anyMatch(a -> a.getDni().equals(dni) && (idExcluido == null || a.getId() != idExcluido));
    }

    @Override
    public Optional<Alumno> buscarPorCodigo(String codigoEstudiante) {
        return alumnos.stream().filter(a -> a.getCodigoEstudiante().equals(codigoEstudiante)).findFirst();
    }
}
