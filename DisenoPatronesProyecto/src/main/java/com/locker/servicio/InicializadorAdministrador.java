package com.locker.servicio;

import com.locker.dao.EmpleadoDAO;
import com.locker.excepcion.NegocioException;
import com.locker.modelo.persona.DatosPersona;
import com.locker.modelo.registro.Registro;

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
