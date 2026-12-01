package com.safelocker.controlador;

import com.safelocker.servicio.ReservaFacade;
import com.safelocker.vista.Mensajes;
import com.safelocker.vista.Modulo;
import com.safelocker.vista.VentanaPrincipal;

import javax.swing.Timer;
import java.util.Map;

/** Navegación entre módulos, cierre de sesión y revisión periódica de reservas vencidas. */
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
        // Cada 30 s se aplican los vencimientos (15 min sin recoger / plazo cumplido)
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
