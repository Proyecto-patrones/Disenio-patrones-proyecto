package com.safelocker.modelo.registro;

import com.safelocker.dao.AlumnoDAO;
import com.safelocker.excepcion.ValidacionException;
import com.safelocker.modelo.persona.Alumno;
import com.safelocker.modelo.persona.DatosPersona;
import com.safelocker.modelo.persona.EstadoPersona;

/** Creador concreto del Factory Method (como "LogisticaTerrestre"): fabrica Alumno. */
public class RegistroAlumno extends Registro {

    private static final String PATRON_CORREO = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$";
    private static final String PATRON_CODIGO = "^U\\d{8}$";

    public RegistroAlumno(AlumnoDAO dao) {
        super(dao);
    }

    @Override
    public Alumno crearPersona(DatosPersona datos) {
        return new Alumno(0, datos.codigoEstudiante, datos.dni, datos.nombres, datos.apellidos,
                datos.telefono, datos.correo, datos.carrera, EstadoPersona.ACTIVO);
    }

    @Override
    protected void validarEspecifico(DatosPersona datos, boolean esAlta) {
        datos.codigoEstudiante = datos.codigoEstudiante.trim().toUpperCase();
        if (!datos.codigoEstudiante.matches(PATRON_CODIGO)) {
            throw new ValidacionException("El código de estudiante debe ser la letra U seguida de 8 dígitos (ej. U24310545).");
        }
        if (!datos.correo.matches(PATRON_CORREO)) {
            throw new ValidacionException("El correo del alumno no tiene un formato válido.");
        }
    }
}
