package com.safelocker.vista;

import com.safelocker.vista.componentes.Estilo;
import com.safelocker.vista.componentes.Iconos;
import com.safelocker.vista.componentes.LogoLocker;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.RoundRectangle2D;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

/** Menú lateral azul con el logo, los módulos y el botón Salir. */
public class BarraLateral extends JPanel {

    private final Map<Modulo, ItemMenu> items = new EnumMap<>(Modulo.class);
    private final JButton salir = new JButton("Salir");
    private Consumer<Modulo> alNavegar = m -> { };

    public BarraLateral(boolean esAdministrador) {
        super(new BorderLayout());
        setPreferredSize(new Dimension(235, 0));
        setOpaque(false);

        JPanel arriba = new JPanel();
        arriba.setOpaque(false);
        arriba.setLayout(new BoxLayout(arriba, BoxLayout.Y_AXIS));
        arriba.setBorder(BorderFactory.createEmptyBorder(26, 16, 0, 16));

        LogoLocker logo = new LogoLocker(true, 150, 150);
        logo.setAlignmentX(CENTER_ALIGNMENT);
        arriba.add(logo);
        arriba.add(Box.createVerticalStrut(12));
        JPanel linea = new JPanel();
        linea.setBackground(new Color(0x3C5FB0));
        linea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        linea.setPreferredSize(new Dimension(1, 1));
        arriba.add(linea);
        arriba.add(Box.createVerticalStrut(22));

        agregar(arriba, Modulo.INICIO, Iconos.inicio(24, Color.WHITE));
        agregar(arriba, Modulo.RESERVAR, Iconos.calendario(24, Color.WHITE));
        agregar(arriba, Modulo.ENTREGAR_LLAVE, Iconos.llave(24, Color.WHITE));
        agregar(arriba, Modulo.RECIBIR_LLAVE, Iconos.recibirLlave(24, Color.WHITE));
        if (esAdministrador) {
            agregar(arriba, Modulo.ADMINISTRACION, Iconos.engranaje(24, Color.WHITE));
        }
        add(arriba, BorderLayout.NORTH);

        salir.setForeground(Color.WHITE);
        salir.setBackground(new Color(0x1D4FC0));
        salir.setFont(Estilo.negrita(11f));
        salir.setFocusPainted(false);
        salir.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        salir.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JPanel abajo = new JPanel(new BorderLayout());
        abajo.setOpaque(false);
        abajo.setBorder(BorderFactory.createEmptyBorder(0, 14, 22, 0));
        JPanel contenedor = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
        contenedor.setOpaque(false);
        contenedor.add(salir);
        abajo.add(contenedor, BorderLayout.WEST);
        add(abajo, BorderLayout.SOUTH);
    }

    private void agregar(JPanel panel, Modulo modulo, Icon icono) {
        ItemMenu item = new ItemMenu(modulo.getTitulo(), icono);
        item.addActionListener(e -> alNavegar.accept(modulo));
        items.put(modulo, item);
        panel.add(item);
        panel.add(Box.createVerticalStrut(8));
    }

    public void setAlNavegar(Consumer<Modulo> alNavegar) {
        this.alNavegar = alNavegar;
    }

    public void setAlSalir(Runnable accion) {
        salir.addActionListener(e -> accion.run());
    }

    public void marcar(Modulo modulo) {
        items.forEach((m, item) -> item.setActivo(m == modulo));
    }

    @Override
    protected void paintComponent(Graphics graficos) {
        Graphics2D g = (Graphics2D) graficos.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(new GradientPaint(0, 0, Estilo.AZUL_MENU_ARRIBA, 0, getHeight(), Estilo.AZUL_MENU_ABAJO));
        g.fillRect(0, 0, getWidth(), getHeight());
        // Curvas decorativas del pie del menú
        g.setColor(new Color(0x3B66C4));
        g.draw(new Arc2D.Double(-getWidth() * 0.2, getHeight() - 150, getWidth() * 1.9, 400, 100, 60, Arc2D.OPEN));
        g.setColor(new Color(0x2A4C9C));
        g.draw(new Arc2D.Double(-getWidth() * 0.5, getHeight() - 90, getWidth() * 2.3, 400, 95, 60, Arc2D.OPEN));
        g.dispose();
        super.paintComponent(graficos);
    }

    /** Botón del menú: resalta con un fondo redondeado cuando es el módulo activo. */
    private static class ItemMenu extends JButton {

        private boolean activo;

        ItemMenu(String texto, Icon icono) {
            super(texto, icono);
            setForeground(Color.WHITE);
            setFont(Estilo.fuente(15f));
            setHorizontalAlignment(LEFT);
            setIconTextGap(16);
            setBorder(BorderFactory.createEmptyBorder(11, 14, 11, 10));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(CENTER_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        }

        void setActivo(boolean activo) {
            this.activo = activo;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graficos) {
            if (activo) {
                Graphics2D g = (Graphics2D) graficos.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(Estilo.AZUL_ITEM);
                g.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 14, 14));
                g.dispose();
            }
            super.paintComponent(graficos);
        }
    }
}
