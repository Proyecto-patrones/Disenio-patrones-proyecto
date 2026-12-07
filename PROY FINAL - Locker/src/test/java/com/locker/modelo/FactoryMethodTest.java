package com.locker.modelo;

import com.locker.excepcion.ValidacionException;
import com.locker.falsos.EmpleadoDAOEnMemoria;
import com.locker.modelo.persona.Administrador;
import com.locker.modelo.persona.DatosPersona;
import com.locker.modelo.persona.Empleado;
import com.locker.modelo.persona.Persona;
import com.locker.modelo.persona.Rol;
import com.locker.modelo.registro.Registro;
import com.locker.modelo.registro.RegistroAdministrador;
import com.locker.modelo.registro.RegistroEmpleado;
import com.locker.servicio.ServicioClaves;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// pruebas del Factory Method: una fábrica de empleados y una fábrica de administradores
class FactoryMethodTest {

    private final EmpleadoDAOEnMemoria empleadoDAO = new EmpleadoDAOEnMemoria();
    private final Registro registroEmpleado = new RegistroEmpleado(empleadoDAO, new ServicioClaves());
    private final Registro registroAdministrador = new RegistroAdministrador(empleadoDAO, new ServicioClaves());

    private DatosPersona datos() {
        DatosPersona d = new DatosPersona();
        d.dni = "12345678";
        d.nombres = "Luque";
        d.apellidos = "Serna";
        d.telefono = "999999999";
        d.clave = "clave-segura-1";
        return d;
    }

    @Test
    void registro_empleado_crea_un_empleado_con_la_clave_en_hash() {
        Empleado empleado = (Empleado) registroEmpleado.registrar(datos());
        assertEquals("EMPLEADO", empleado.getTipo());
        assertEquals(Rol.EMPLEADO, empleado.getRol());
        assertNotEquals(Administrador.class, empleado.getClass());
        assertFalse(empleado.esAdministrador());
        assertTrue(!empleado.getClaveHash().contains("clave-segura-1"), "la clave no se guarda en claro");
    }

    @Test
    void registro_administrador_crea_un_administrador() {
        Persona persona = registroAdministrador.registrar(datos());
        assertTrue(persona instanceof Administrador);
        assertEquals(Rol.ADMINISTRADOR, ((Administrador) persona).getRol());
        assertTrue(((Administrador) persona).esAdministrador());
    }

    @Test
    void cada_fabrica_crea_un_producto_distinto_a_partir_de_los_mismos_datos() {
        Persona empleado = registroEmpleado.crearPersona(datos());
        Persona administrador = registroAdministrador.crearPersona(datos());
        assertNotEquals(empleado.getClass(), administrador.getClass());
    }

    @Test
    void el_producto_registrado_queda_guardado_con_su_id() {
        Persona persona = registroAdministrador.registrar(datos());
        assertTrue(persona.getId() > 0);
        assertTrue(empleadoDAO.existeAdministradorActivo());
    }

    @Test
    void rechaza_dni_invalido() {
        DatosPersona d = datos();
        d.dni = "1234567";
        assertThrows(ValidacionException.class, () -> registroEmpleado.registrar(d));
        d.dni = "1234567A";
        assertThrows(ValidacionException.class, () -> registroEmpleado.registrar(d));
    }

    @Test
    void rechaza_nombres_o_apellidos_vacios() {
        DatosPersona d = datos();
        d.nombres = "  ";
        assertThrows(ValidacionException.class, () -> registroEmpleado.registrar(d));
        DatosPersona e = datos();
        e.apellidos = "";
        assertThrows(ValidacionException.class, () -> registroAdministrador.registrar(e));
    }

    @Test
    void rechaza_dni_repetido_aunque_se_use_la_otra_fabrica() {
        registroEmpleado.registrar(datos());
        assertThrows(ValidacionException.class, () -> registroAdministrador.registrar(datos()));
    }

    @Test
    void rechaza_telefono_invalido_y_clave_corta_o_vacia() {
        DatosPersona d = datos();
        d.telefono = "12345";
        assertThrows(ValidacionException.class, () -> registroEmpleado.registrar(d));
        d.telefono = "999999999";
        d.clave = "corta";
        assertThrows(ValidacionException.class, () -> registroEmpleado.registrar(d));
        assertThrows(ValidacionException.class, () -> registroAdministrador.registrar(d));
        d.clave = "";
        assertThrows(ValidacionException.class, () -> registroEmpleado.registrar(d));
    }
}
