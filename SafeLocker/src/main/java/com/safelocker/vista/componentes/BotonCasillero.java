package com.safelocker.vista.componentes;

import com.safelocker.modelo.casillero.EstadoCasillero;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.Map;

/**
 * Representación visual de un casillero (solo vista: el prototipo es el objeto de dominio
 * Casillero, nunca este botón). Colores: Disponible verde, Pendiente naranja, Ocupado plomo,
 * Seleccionado azul.
 */
public class BotonCasillero extends JButton {

    private static final Map<EstadoCasillero.Tipo, Color> COLORES = Map.of(
            EstadoCasillero.Tipo.DISPONIBLE, Estilo.CASILLERO_DISPONIBLE,
            EstadoCasillero.Tipo.PENDIENTE, Estilo.CASILLERO_PENDIENTE,
            EstadoCasillero.Tipo.OCUPADO, Estilo.CASILLERO_OCUPADO);

    private final EstadoCasillero.Tipo tipo;
    private boolean seleccionado;

    public BotonCasillero(String codigo, EstadoCasillero.Tipo tipo) {
        super(codigo);
        this.tipo = tipo;
        setForeground(Color.WHITE);
        setFont(Estilo.negrita(10.5f));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setMargin(new java.awt.Insets(0, 0, 0, 0));
        setCursor(Cursor.getPredefinedCursor(esSeleccionable() ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
    }

    /** Solo los casilleros disponibles se pueden elegir (el botón no se deshabilita para conservar el texto blanco). */
    public boolean esSeleccionable() {
        return tipo == EstadoCasillero.Tipo.DISPONIBLE;
    }

    public void setSeleccionado(boolean seleccionado) {
        this.seleccionado = seleccionado;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graficos) {
        Graphics2D g = (Graphics2D) graficos.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(seleccionado ? Estilo.CASILLERO_SELECCIONADO : COLORES.get(tipo));
        g.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 6, 6));
        g.dispose();
        super.paintComponent(graficos);
    }
}
