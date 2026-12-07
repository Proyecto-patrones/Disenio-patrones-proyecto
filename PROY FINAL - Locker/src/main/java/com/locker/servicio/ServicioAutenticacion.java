package com.locker.servicio;

import com.locker.dao.EmpleadoDAO;
import com.locker.excepcion.AutenticacionException;
import com.locker.modelo.persona.UsuarioSistema;
import com.locker.modelo.persona.EstadoPersona;

import java.util.Optional;

public class ServicioAutenticacion {

    private static final String MENSAJE_CREDENCIALES = "DNI o contraseña incorrectos.";

    private final EmpleadoDAO empleadoDAO;
    private final ServicioClaves claves;

    public ServicioAutenticacion(EmpleadoDAO empleadoDAO, ServicioClaves claves) {
        this.empleadoDAO = empleadoDAO;
        this.claves = claves;
    }

    public UsuarioSistema autenticar(String dni, String clave) {
        if (dni == null || dni.isBlank() || clave == null || clave.isEmpty()) {
            throw new AutenticacionException("Ingresa tu DNI y tu contraseña.");
        }
        Optional<UsuarioSistema> encontrado = empleadoDAO.buscarPorDni(dni.trim());

        if (encontrado.isEmpty() || !claves.verificar(clave, encontrado.get().getClaveHash())) {
            throw new AutenticacionException(MENSAJE_CREDENCIALES);
        }
        UsuarioSistema empleado = encontrado.get();
        if (empleado.getEstado() != EstadoPersona.ACTIVO) {
            throw new AutenticacionException("Tu usuario está inactivo. Comunícate con un administrador.");
        }
        return empleado;
    }
}
