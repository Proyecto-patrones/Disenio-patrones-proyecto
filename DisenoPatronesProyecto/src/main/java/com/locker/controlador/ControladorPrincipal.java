package com.locker.controlador;

import com.locker.servicio.ReservaFacade;
import com.locker.vista.Mensajes;
import com.locker.vista.Modulo;
import com.locker.vista.VentanaPrincipal;

import javax.swing.Timer;
import java.util.Map;

public class ControladorPrincipal {

    private static final int REVISION_MS = 30_000;

    private final VentanaPrincipal ventana;
    private final Map<Modulo, ControladorModulo> modulos;
    private final Timer revision;
    private Modulo actual = Modulo.INICIO;

    public ControladorPrincipal(VentanaPrincipal ventana, Map<Modulo, ControladorModulo> modulos,
                                ReservaFacade facade, Runnable alCerrarSesion) {
        this.ventana = ventana;
        this.modulos = modulos;

        this.revision = new Timer(REVISION_MS, e -> {
            facade.actualizarVencimientos();
            if (actual == Modulo.INICIO) {
                modulos.get(Modulo.INICIO).alMostrar();
            }
        });
        ventana.setAlNavegar(this::irA);
        ventana.setAlSalir(() -> {
            if (Mensajes.confirmar(ventana, "¿Deseas cerrar sesión?")) {
                revision.stop();
                alCerrarSesion.run();
            }
        });
    }

    public void iniciar() {
        irA(Modulo.INICIO);
        revision.start();
    }

    private void irA(Modulo modulo) {
        actual = modulo;
        ventana.mostrar(modulo);
        modulos.get(modulo).alMostrar();
    }
}
