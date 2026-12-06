package com.locker.controlador;

import com.locker.modelo.persona.UsuarioSistema;
import com.locker.servicio.ServicioAutenticacion;
import com.locker.vista.Mensajes;
import com.locker.vista.VentanaLogin;

import java.util.function.Consumer;

public class ControladorLogin {

    private final VentanaLogin vista;
    private final ServicioAutenticacion autenticacion;
    private final Consumer<UsuarioSistema> alIngresar;

    public ControladorLogin(VentanaLogin vista, ServicioAutenticacion autenticacion, Consumer<UsuarioSistema> alIngresar) {
        this.vista = vista;
        this.autenticacion = autenticacion;
        this.alIngresar = alIngresar;
        vista.setAlIngresar(this::iniciarSesion);
    }

    private void iniciarSesion() {
        UsuarioSistema[] ingresado = new UsuarioSistema[1];
        boolean correcto = Mensajes.proteger(vista,
                () -> ingresado[0] = autenticacion.autenticar(vista.getDni(), vista.getClave()));
        if (correcto) {
            alIngresar.accept(ingresado[0]);
        } else {
            vista.limpiarClave();
        }
    }
}
