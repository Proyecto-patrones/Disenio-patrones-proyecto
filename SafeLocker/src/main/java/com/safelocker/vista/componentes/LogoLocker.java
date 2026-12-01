package com.safelocker.vista.componentes;

import javax.imageio.ImageIO;
import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

/**
 * Logo oficial de LOCKER (casillero azul + nombre), cargado desde resources/imagenes.
 * Sobre fondos oscuros (barra lateral) se dibuja dentro de una placa blanca redondeada.
 */
public class LogoLocker extends JComponent {

    private static final String RECURSO = "/imagenes/logo-locker.png";
    private static final BufferedImage IMAGEN = cargar();

    private final boolean sobrePlaca;

    public LogoLocker(boolean sobrePlaca, int ancho, int alto) {
        this.sobrePlaca = sobrePlaca;
        setPreferredSize(new Dimension(ancho, alto));
        setMaximumSize(new Dimension(ancho, alto));
        setOpaque(false);
    }

    private static BufferedImage cargar() {
        try (InputStream in = LogoLocker.class.getResourceAsStream(RECURSO)) {
            return in == null ? null : ImageIO.read(in);
        } catch (IOException e) {
            return null;   // sin imagen simplemente no se dibuja el logo
        }
    }

    @Override
    protected void paintComponent(Graphics graficos) {
        if (IMAGEN == null) {
            return;
        }
        Graphics2D g = (Graphics2D) graficos.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        int margen = sobrePlaca ? 10 : 0;
        if (sobrePlaca) {
            g.setColor(Color.WHITE);
            g.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 18, 18));
        }
        double disponibleAncho = getWidth() - margen * 2;
        double disponibleAlto = getHeight() - margen * 2;
        double escala = Math.min(disponibleAncho / IMAGEN.getWidth(), disponibleAlto / IMAGEN.getHeight());
        int w = (int) Math.round(IMAGEN.getWidth() * escala);
        int h = (int) Math.round(IMAGEN.getHeight() * escala);
        g.drawImage(IMAGEN, (getWidth() - w) / 2, (getHeight() - h) / 2, w, h, null);
        g.dispose();
    }
}
