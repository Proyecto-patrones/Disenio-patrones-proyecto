package com.locker.servicio;

import com.locker.dao.EmpleadoDAO;
import com.locker.dao.ReservaDAO;
import com.locker.excepcion.NegocioException;
import com.locker.modelo.persona.DatosPersona;
import com.locker.modelo.persona.UsuarioSistema;
import com.locker.modelo.persona.EstadoPersona;
import com.locker.modelo.persona.Rol;
import com.locker.modelo.registro.Registro;

import java.util.List;
import java.util.Map;

public class ServicioEmpleados {

    private final EmpleadoDAO empleadoDAO;
    private final ReservaDAO reservaDAO;
    private final Map<Rol, Registro> registros;

    public ServicioEmpleados(EmpleadoDAO empleadoDAO, ReservaDAO reservaDAO,
                             Map<Rol, Registro> registros) {
        this.empleadoDAO = empleadoDAO;
        this.reservaDAO = reservaDAO;
        this.registros = registros;
    }

    public List<UsuarioSistema> listar() {
        return empleadoDAO.listar();
    }

    public void registrar(DatosPersona datos) {
        registros.get(datos.rol).registrar(datos);
    }

    public void actualizar(long id, DatosPersona datos, long idSolicitante) {
        UsuarioSistema empleado = empleadoDAO.buscarPorId(id)
                .orElseThrow(() -> new NegocioException("El empleado seleccionado ya no existe."));
        Registro registro = registros.get(datos.rol);
        registro.validar(datos, id);
        boolean pierdeAcceso = datos.estado != EstadoPersona.ACTIVO
                || (empleado.esAdministrador() && datos.rol != Rol.ADMINISTRADOR);
        if (id == idSolicitante && pierdeAcceso) {
            throw new NegocioException("No puedes inactivar tu propio usuario ni quitarte el rol de administrador.");
        }
        // la fábrica del rol elegido crea el empleado actualizado
        UsuarioSistema actualizado = (UsuarioSistema) registro.crearPersona(datos);
        actualizado.setId(id);
        if (datos.clave.isEmpty()) {
            actualizado.setClaveHash(empleado.getClaveHash());
        }
        empleadoDAO.actualizar(actualizado);
    }

    public void eliminar(long id, long idSolicitante) {
        if (id == idSolicitante) {
            throw new NegocioException("No puedes eliminar tu propio usuario.");
        }
        if (reservaDAO.existenReservasDePersona(id)) {
            throw new NegocioException("No se puede eliminar: el empleado tiene reservas registradas.\n"
                    + "Cambia su estado a INACTIVO en vez de eliminarlo.");
        }
        empleadoDAO.marcarEliminado(id);
    }
}
