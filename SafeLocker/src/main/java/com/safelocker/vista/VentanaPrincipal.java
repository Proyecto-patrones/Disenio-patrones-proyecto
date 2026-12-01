package com.safelocker.vista;

import com.safelocker.vista.componentes.Estilo;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.util.function.Consumer;

/** Ventana principal: menú lateral a la izquierda y el módulo activo a la derecha. */
public class VentanaPrincipal extends JFrame {

    private final BarraLateral barra;
    private final CardLayout cartas = new CardLayout();
    private final JPanel contenido = new JPanel(cartas);

    public VentanaPrincipal(boolean esAdministrador) {
        super("SafeLocker - Sistema de Gestión de Casilleros");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1180, 720));
        setSize(1320, 820);
        setLocationRelativeTo(null);

        barra = new BarraLateral(esAdministrador);
        contenido.setBackground(Estilo.FONDO);
        setLayout(new BorderLayout());
        add(barra, BorderLayout.WEST);
        add(contenido, BorderLayout.CENTER);
    }

    public void agregarModulo(Modulo modulo, JComponent vista) {
        contenido.add(vista, modulo.name());
    }

    public void mostrar(Modulo modulo) {
        cartas.show(contenido, modulo.name());
        barra.marcar(modulo);
    }

    public void setAlNavegar(Consumer<Modulo> accion) {
        barra.setAlNavegar(accion);
    }

    public void setAlSalir(Runnable accion) {
        barra.setAlSalir(accion);
    }
}
