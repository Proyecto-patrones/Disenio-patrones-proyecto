package com.safelocker.modelo;

import com.safelocker.excepcion.ValidacionException;
import com.safelocker.falsos.AlumnoDAOEnMemoria;
import com.safelocker.falsos.EmpleadoDAOEnMemoria;
import com.safelocker.modelo.persona.Alumno;
import com.safelocker.modelo.persona.DatosPersona;
import com.safelocker.modelo.persona.Empleado;
import com.safelocker.modelo.persona.Persona;
import com.safelocker.modelo.persona.Rol;
import com.safelocker.modelo.registro.Registro;
import com.safelocker.modelo.registro.RegistroAlumno;
import com.safelocker.modelo.registro.RegistroEmpleado;
import com.safelocker.servicio.ServicioClaves;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Evidencia del Factory Method: cada Registro fabrica su tipo de Persona. */
class FactoryMethodTest {

    private final AlumnoDAOEnMemoria alumnoDAO = new AlumnoDAOEnMemoria();
    private final EmpleadoDAOEnMemoria empleadoDAO = new EmpleadoDAOEnMemoria();
    private final Registro registroAlumno = new RegistroAlumno(alumnoDAO);
    private final Registro registroEmpleado = new RegistroEmpleado(empleadoDAO, new ServicioClaves());

    private DatosPersona datosAlumno() {
        DatosPersona d = new DatosPersona();
        d.codigoEstudiante = "U24310545";
        d.dni = "73456789";
        d.nombres = "Jorge";
        d.apellidos = "Pérez";
        d.telefono = "987654321";
        d.correo = "U24310545@utp.edu.pe";
        d.carrera = "Ingeniería de Sistemas";
        return d;
    }

    private DatosPersona datosEmpleado() {
        DatosPersona d = new DatosPersona();
        d.dni = "12345678";
        d.nombres = "Luque";
        d.apellidos = "Serna";
        d.telefono = "999999999";
        d.clave = "clave-segura-1";
        d.rol = Rol.ADMINISTRADOR;
        return d;
    }

    @Test
    void registro_alumno_crea_un_alumno() {
        Persona persona = registroAlumno.registrar(datosAlumno());
        assertTrue(persona instanceof Alumno);
        assertEquals("ALUMNO", persona.getTipo());
    }

    @Test
    void registro_empleado_crea_un_empleado_con_la_clave_en_hash() {
        Empleado empleado = (Empleado) registroEmpleado.registrar(datosEmpleado());
        assertEquals("EMPLEADO", empleado.getTipo());
        assertEquals(Rol.ADMINISTRADOR, empleado.getRol());
        assertTrue(!empleado.getClaveHash().contains("clave-segura-1"), "la clave no se guarda en claro");
    }

    @Test
    void rechaza_dni_invalido() {
        DatosPersona d = datosAlumno();
        d.dni = "1234567";
        assertThrows(ValidacionException.class, () -> registroAlumno.registrar(d));
        d.dni = "1234567A";
        assertThrows(ValidacionException.class, () -> registroAlumno.registrar(d));
    }

    @Test
    void rechaza_correo_invalido_del_alumno() {
        DatosPersona d = datosAlumno();
        d.correo = "correo-sin-arroba";
        assertThrows(ValidacionException.class, () -> registroAlumno.registrar(d));
    }

    @Test
    void rechaza_dni_repetido() {
        registroEmpleado.registrar(datosEmpleado());
        assertThrows(ValidacionException.class, () -> registroEmpleado.registrar(datosEmpleado()));
    }

    @Test
    void rechaza_telefono_invalido_y_clave_corta() {
        DatosPersona d = datosEmpleado();
        d.telefono = "12345";
        assertThrows(ValidacionException.class, () -> registroEmpleado.registrar(d));
        d.telefono = "999999999";
        d.clave = "corta";
        assertThrows(ValidacionException.class, () -> registroEmpleado.registrar(d));
        d.clave = "";
        assertThrows(ValidacionException.class, () -> registroEmpleado.registrar(d));
    }
}
