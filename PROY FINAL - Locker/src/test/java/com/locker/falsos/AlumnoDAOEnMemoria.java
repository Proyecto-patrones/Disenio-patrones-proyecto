package com.locker.falsos;

import com.locker.dao.AlumnoDAO;
import com.locker.modelo.persona.Alumno;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Simula el padrón de alumnos de la universidad (solo lectura para el sistema)
public class AlumnoDAOEnMemoria implements AlumnoDAO {

    private final List<Alumno> alumnos = new ArrayList<>();
    private long siguienteId = 1;

    public void agregar(Alumno alumno) {
        alumno.setId(siguienteId++);
        alumnos.add(alumno);
    }

    @Override
    public Optional<Alumno> buscarPorCodigo(String codigoEstudiante) {
        return alumnos.stream().filter(a -> a.getCodigoEstudiante().equals(codigoEstudiante)).findFirst();
    }
}
