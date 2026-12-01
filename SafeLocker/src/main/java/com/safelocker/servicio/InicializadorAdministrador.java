package com.safelocker.servicio;

import com.safelocker.dao.EmpleadoDAO;
import com.safelocker.excepcion.NegocioException;
import com.safelocker.modelo.persona.DatosPersona;
import com.safelocker.modelo.registro.Registro;

/**
 * Crea el primer administrador usando RegistroEmpleado (Factory Method) con los datos de
 * config.properties; así ninguna contraseña ni hash queda escrito en el repositorio.
 * Solo se crea si todavía no existe ningún administrador activo.
 */
public class InicializadorAdministrador {

    private final EmpleadoDAO empleadoDAO;
    private final Registro registro;
    private final DatosPersona datosAdministrador;

    public InicializadorAdministrador(EmpleadoDAO empleadoDAO, Registro registro,
                                      DatosPersona datosAdministrador) {
        this.empleadoDAO = empleadoDAO;
        this.registro = registro;
        this.datosAdministrador = datosAdministrador;
    }

    public void crearSiNoExiste() {
        if (empleadoDAO.existeAdministradorActivo()) {
            return;
        }
        if (datosAdministrador.clave.isEmpty()) {
            throw new NegocioException("No hay ningún administrador en el sistema.\n"
                    + "Completa admin.dni y admin.clave en config.properties (mínimo 8 caracteres) y vuelve a abrir.");
        }
        registro.registrar(datosAdministrador);
    }
}
