package com.locker.servicio;

import com.locker.servicio.ServicioAutenticacion;
import com.locker.servicio.ServicioClaves;
import com.locker.excepcion.AutenticacionException;
import com.locker.falsos.EmpleadoDAOEnMemoria;
import com.locker.modelo.persona.Administrador;
import com.locker.modelo.persona.Empleado;
import com.locker.modelo.persona.EstadoPersona;
import com.locker.modelo.persona.Rol;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClavesYLoginTest {

    private final ServicioClaves claves = new ServicioClaves();
    private final EmpleadoDAOEnMemoria dao = new EmpleadoDAOEnMemoria();
    private final ServicioAutenticacion autenticacion = new ServicioAutenticacion(dao, claves);

    @BeforeEach
    void preparar() {
        dao.insertar(new Administrador(0, "12345678", "Luque", "Serna", "999999999",
                EstadoPersona.ACTIVO, claves.generarHash("clave-segura-1")));
        dao.insertar(new Empleado(0, "87654321", "Diego", "Ayay", "988888888",
                EstadoPersona.INACTIVO, claves.generarHash("otra-clave-9")));
    }

    @Test
    void la_misma_clave_genera_hashes_distintos_por_la_sal() {
        assertNotEquals(claves.generarHash("miClave123"), claves.generarHash("miClave123"));
    }

    @Test
    void verifica_la_clave_buena_y_la_mala() {
        String hash = claves.generarHash("miClave123");
        assertTrue(claves.verificar("miClave123", hash));
        assertFalse(claves.verificar("miClave124", hash));
        assertFalse(claves.verificar("miClave123", "hash-corrupto"));
    }

    @Test
    void el_hash_no_contiene_la_clave_en_claro() {
        assertFalse(claves.generarHash("miClave123").contains("miClave123"));
    }

    @Test
    void login_correcto_devuelve_al_empleado() {
        assertEquals("Luque", autenticacion.autenticar("12345678", "clave-segura-1").getNombres());
    }

    @Test
    void rechaza_dni_inexistente() {
        assertThrows(AutenticacionException.class, () -> autenticacion.autenticar("00000000", "clave-segura-1"));
    }

    @Test
    void rechaza_contrasena_incorrecta() {
        assertThrows(AutenticacionException.class, () -> autenticacion.autenticar("12345678", "incorrecta"));
    }

    @Test
    void rechaza_empleado_inactivo_aunque_la_clave_sea_buena() {
        assertThrows(AutenticacionException.class, () -> autenticacion.autenticar("87654321", "otra-clave-9"));
    }

    @Test
    void rechaza_campos_vacios() {
        assertThrows(AutenticacionException.class, () -> autenticacion.autenticar("", ""));
    }
}
