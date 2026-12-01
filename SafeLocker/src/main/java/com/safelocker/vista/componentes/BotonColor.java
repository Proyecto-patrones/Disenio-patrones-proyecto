package com.safelocker.vista.componentes;

import javax.swing.Icon;
import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/** Botón plano con esquinas redondeadas y color de fondo propio (azul, rojo, morado...). */
public class BotonColor extends JButton {

    private final Color base;
    private boolean encima;

    public BotonColor(String texto, Color fondo, Icon icono) {
        super(texto, icono);
        this.base = fondo;
        setForeground(Color.WHITE);
        setFont(Estilo.negrita(13f));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setIconTextGap(8);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { encima = true; repaint(); }

            @Override
            public void mouseExited(MouseEvent e) { encima = false; repaint(); }
        });
    }

    public BotonColor(String texto, Color fondo) {
        this(texto, fondo, null);
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width + 24, Math.max(d.height, 34));
    }

    @Override
    protected void paintComponent(Graphics graficos) {
        Graphics2D g = (Graphics2D) graficos.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color color = !isEnabled() ? new Color(0xC9CDD6) : (encima ? base.brighter() : base);
        g.setColor(color);
        g.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));
        g.dispose();
        super.paintComponent(graficos);
    }
}
