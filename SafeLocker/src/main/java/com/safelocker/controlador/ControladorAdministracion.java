package com.safelocker.controlador;

import com.safelocker.modelo.persona.Empleado;
import com.safelocker.servicio.ServicioEmpleados;
import com.safelocker.vista.Mensajes;
import com.safelocker.vista.PanelAdministracion;

/** Administración de empleados (solo ADMINISTRADOR): registrar, actualizar, eliminar y limpiar. */
public class ControladorAdministracion implements ControladorModulo {

    private final PanelAdministracion vista;
    private final ServicioEmpleados servicio;
    private final Empleado usuario;

    public ControladorAdministracion(PanelAdministracion vista, ServicioEmpleados servicio, Empleado usuario) {
        this.vista = vista;
        this.servicio = servicio;
        this.usuario = usuario;
        vista.setAlRegistrar(this::registrar);
        vista.setAlActualizar(this::actualizar);
        vista.setAlEliminar(this::eliminar);
        vista.setAlLimpiar(vista::limpiarFormulario);
    }

    @Override
    public void alMostrar() {
        vista.setUsuario(usuario.getNombreCompleto());
        Mensajes.proteger(vista, this::recargar);
    }

    private void recargar() {
        vista.mostrarEmpleados(servicio.listar());
    }

    private void registrar() {
        Mensajes.proteger(vista, () -> {
            servicio.registrar(vista.leerFormulario());
            vista.limpiarFormulario();
            recargar();
            Mensajes.informar(vista, "Empleado registrado correctamente.");
        });
    }

    private void actualizar() {
        long id = vista.getIdSeleccionado();
        if (id < 0) {
            Mensajes.advertir(vista, "Selecciona un empleado de la lista para actualizarlo.");
            return;
        }
        Mensajes.proteger(vista, () -> {
            servicio.actualizar(id, vista.leerFormulario(), usuario.getId());
            vista.limpiarFormulario();
            recargar();
            Mensajes.informar(vista, "Empleado actualizado correctamente.");
        });
    }

    private void eliminar() {
        long id = vista.getIdSeleccionado();
        if (id < 0) {
            Mensajes.advertir(vista, "Selecciona un empleado de la lista para eliminarlo.");
            return;
        }
        if (!Mensajes.confirmar(vista, "¿Seguro que deseas eliminar al empleado seleccionado?")) {
            return;
        }
        Mensajes.proteger(vista, () -> {
            servicio.eliminar(id, usuario.getId());
            vista.limpiarFormulario();
            recargar();
            Mensajes.informar(vista, "Empleado eliminado.");
        });
    }
}
