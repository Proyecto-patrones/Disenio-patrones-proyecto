package com.safelocker.servicio;

import com.safelocker.dao.EmpleadoDAO;
import com.safelocker.excepcion.AutenticacionException;
import com.safelocker.modelo.persona.Empleado;
import com.safelocker.modelo.persona.EstadoPersona;

import java.util.Optional;

/** Inicio de sesión de empleados (usuario = DNI). Depende de abstracciones (DAO y claves). */
public class ServicioAutenticacion {

    private static final String MENSAJE_CREDENCIALES = "DNI o contraseña incorrectos.";

    private final EmpleadoDAO empleadoDAO;
    private final ServicioClaves claves;

    public ServicioAutenticacion(EmpleadoDAO empleadoDAO, ServicioClaves claves) {
        this.empleadoDAO = empleadoDAO;
        this.claves = claves;
    }

    public Empleado autenticar(String dni, String clave) {
        if (dni == null || dni.isBlank() || clave == null || clave.isEmpty()) {
            throw new AutenticacionException("Ingresa tu DNI y tu contraseña.");
        }
        Optional<Empleado> encontrado = empleadoDAO.buscarPorDni(dni.trim());
        // Mismo mensaje para "no existe" y "clave mala": no revela qué DNI están registrados
        if (encontrado.isEmpty() || !claves.verificar(clave, encontrado.get().getClaveHash())) {
            throw new AutenticacionException(MENSAJE_CREDENCIALES);
        }
        Empleado empleado = encontrado.get();
        if (empleado.getEstado() != EstadoPersona.ACTIVO) {
            throw new AutenticacionException("Tu usuario está inactivo. Comunícate con un administrador.");
        }
        return empleado;
    }
}
