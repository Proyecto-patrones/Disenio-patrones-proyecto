package com.safelocker.servicio;

import com.safelocker.dao.EmpleadoDAO;
import com.safelocker.dao.ReservaDAO;
import com.safelocker.excepcion.NegocioException;
import com.safelocker.modelo.persona.DatosPersona;
import com.safelocker.modelo.persona.Empleado;
import com.safelocker.modelo.persona.EstadoPersona;
import com.safelocker.modelo.persona.Rol;
import com.safelocker.modelo.registro.Registro;

import java.util.List;

/**
 * Casos de uso del módulo Administración. Registrar usa el Factory Method (Registro);
 * actualizar y eliminar reutilizan sus mismas validaciones.
 */
public class ServicioEmpleados {

    private final EmpleadoDAO empleadoDAO;
    private final ReservaDAO reservaDAO;
    private final Registro registro;
    private final ServicioClaves claves;

    public ServicioEmpleados(EmpleadoDAO empleadoDAO, ReservaDAO reservaDAO,
                             Registro registro, ServicioClaves claves) {
        this.empleadoDAO = empleadoDAO;
        this.reservaDAO = reservaDAO;
        this.registro = registro;
        this.claves = claves;
    }

    public List<Empleado> listar() {
        return empleadoDAO.listar();
    }

    public void registrar(DatosPersona datos) {
        registro.registrar(datos);
    }

    /**
     * Si la contraseña viene vacía se conserva la actual; si trae texto se reemplaza (con hash).
     * @param idSolicitante empleado que hace el cambio (no puede quitarse a sí mismo el acceso).
     */
    public void actualizar(long id, DatosPersona datos, long idSolicitante) {
        Empleado empleado = empleadoDAO.buscarPorId(id)
                .orElseThrow(() -> new NegocioException("El empleado seleccionado ya no existe."));
        registro.validar(datos, id);
        boolean pierdeAcceso = datos.estado != EstadoPersona.ACTIVO
                || (empleado.esAdministrador() && datos.rol != Rol.ADMINISTRADOR);
        if (id == idSolicitante && pierdeAcceso) {
            throw new NegocioException("No puedes inactivar tu propio usuario ni quitarte el rol de administrador.");
        }
        empleado.setDni(datos.dni);
        empleado.setNombres(datos.nombres);
        empleado.setApellidos(datos.apellidos);
        empleado.setTelefono(datos.telefono);
        empleado.setRol(datos.rol);
        empleado.setEstado(datos.estado);
        if (!datos.clave.isEmpty()) {
            empleado.setClaveHash(claves.generarHash(datos.clave));
        }
        empleadoDAO.actualizar(empleado);
    }

    /** Borrado lógico: solo si la persona no tiene reservas. */
    public void eliminar(long id, long idSolicitante) {
        if (id == idSolicitante) {
            throw new NegocioException("No puedes eliminar tu propio usuario.");
        }
        if (reservaDAO.existenReservasDePersona(id)) {
            throw new NegocioException("No se puede eliminar: el empleado tiene reservas registradas.\n"
                    + "Cambia su estado a INACTIVO en lugar de eliminarlo.");
        }
        empleadoDAO.marcarEliminado(id);
    }
}
