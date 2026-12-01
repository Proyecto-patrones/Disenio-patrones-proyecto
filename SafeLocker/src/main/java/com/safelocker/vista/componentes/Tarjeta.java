package com.safelocker.vista.componentes;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/** Panel blanco con esquinas redondeadas y borde suave (las "tarjetas" de las pantallas). */
public class Tarjeta extends JPanel {

    private final int radio;
    private Color relleno = Color.WHITE;
    private Color borde = Estilo.BORDE;

    public Tarjeta(LayoutManager layout, int radio) {
        super(layout);
        this.radio = radio;
        setOpaque(false);
    }

    public Tarjeta(LayoutManager layout) {
        this(layout, 16);
    }

    public void setColores(Color relleno, Color borde) {
        this.relleno = relleno;
        this.borde = borde;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graficos) {
        Graphics2D g = (Graphics2D) graficos.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        RoundRectangle2D.Double forma = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1.5, getHeight() - 1.5, radio, radio);
        g.setColor(relleno);
        g.fill(forma);
        g.setColor(borde);
        g.draw(forma);
        g.dispose();
        super.paintComponent(graficos);
    }
}
