package com.safelocker.controlador;

import com.safelocker.modelo.persona.Empleado;
import com.safelocker.servicio.ServicioAutenticacion;
import com.safelocker.vista.Mensajes;
import com.safelocker.vista.VentanaLogin;

import java.util.function.Consumer;

public class ControladorLogin {

    private final VentanaLogin vista;
    private final ServicioAutenticacion autenticacion;
    private final Consumer<Empleado> alIngresar;

    public ControladorLogin(VentanaLogin vista, ServicioAutenticacion autenticacion, Consumer<Empleado> alIngresar) {
        this.vista = vista;
        this.autenticacion = autenticacion;
        this.alIngresar = alIngresar;
        vista.setAlIngresar(this::iniciarSesion);
    }

    private void iniciarSesion() {
        Empleado[] ingresado = new Empleado[1];
        boolean correcto = Mensajes.proteger(vista,
                () -> ingresado[0] = autenticacion.autenticar(vista.getDni(), vista.getClave()));
        if (correcto) {
            alIngresar.accept(ingresado[0]);
        } else {
            vista.limpiarClave();
        }
    }
}
