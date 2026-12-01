package com.safelocker.vista.componentes;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/** Iconos vectoriales dibujados con Java2D (sin imágenes externas), sobre una cuadrícula de 24x24. */
public final class Iconos {

    private interface Trazo {
        void dibujar(Graphics2D g);
    }

    private Iconos() {
    }

    private static Icon crear(int tamano, Color color, Trazo trazo) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.translate(x, y);
                g2.scale(tamano / 24.0, tamano / 24.0);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                trazo.dibujar(g2);
                g2.dispose();
            }

            @Override
            public int getIconWidth() { return tamano; }

            @Override
            public int getIconHeight() { return tamano; }
        };
    }

    private static void linea(Graphics2D g, double x1, double y1, double x2, double y2) {
        g.draw(new Line2D.Double(x1, y1, x2, y2));
    }

    private static void lineas(Graphics2D g, double... p) {
        Path2D.Double ruta = new Path2D.Double();
        ruta.moveTo(p[0], p[1]);
        for (int i = 2; i < p.length; i += 2) {
            ruta.lineTo(p[i], p[i + 1]);
        }
        g.draw(ruta);
    }

    public static Icon inicio(int t, Color c) {
        return crear(t, c, g -> {
            lineas(g, 3, 11.5, 12, 3.5, 21, 11.5);
            lineas(g, 5.5, 10, 5.5, 20.5, 10, 20.5, 10, 14.5, 14, 14.5, 14, 20.5, 18.5, 20.5, 18.5, 10);
        });
    }

    public static Icon calendario(int t, Color c) {
        return crear(t, c, g -> {
            g.draw(new RoundRectangle2D.Double(3, 5, 18, 16, 4, 4));
            linea(g, 3, 10, 21, 10);
            linea(g, 8, 3, 8, 7);
            linea(g, 16, 3, 16, 7);
            for (double x : new double[]{7.5, 11.5, 15.5}) {
                linea(g, x, 14, x + 0.1, 14);
            }
            linea(g, 7.5, 17.5, 7.6, 17.5);
            linea(g, 11.5, 17.5, 11.6, 17.5);
        });
    }

    public static Icon llave(int t, Color c) {
        return crear(t, c, g -> {
            g.draw(new Ellipse2D.Double(3.5, 11.5, 9, 9));
            lineas(g, 10.5, 12.5, 20, 3.5);
            lineas(g, 16.5, 7, 19, 9.5);
            lineas(g, 13.5, 10, 15.5, 12);
        });
    }

    /** Llave con flecha hacia abajo (menú "Recibir llave"). */
    public static Icon recibirLlave(int t, Color c) {
        return crear(t, c, g -> {
            g.draw(new Ellipse2D.Double(2.5, 9.5, 8, 8));
            lineas(g, 9, 10.5, 15.5, 4);
            lineas(g, 12.5, 7, 14.5, 9);
            lineas(g, 19, 13, 19, 21);
            lineas(g, 15.8, 18, 19, 21.2, 22.2, 18);
        });
    }

    public static Icon engranaje(int t, Color c) {
        return crear(t, c, g -> {
            g.draw(new Ellipse2D.Double(8.5, 8.5, 7, 7));
            g.draw(new Ellipse2D.Double(5, 5, 14, 14));
            for (int i = 0; i < 8; i++) {
                double a = Math.toRadians(i * 45);
                linea(g, 12 + Math.cos(a) * 7, 12 + Math.sin(a) * 7, 12 + Math.cos(a) * 10, 12 + Math.sin(a) * 10);
            }
        });
    }

    public static Icon usuario(int t, Color c) {
        return crear(t, c, g -> {
            g.draw(new Ellipse2D.Double(8, 3.5, 8, 8));
            g.draw(new Arc2D.Double(4.5, 14, 15, 14, 0, 180, Arc2D.OPEN));
        });
    }

    public static Icon candado(int t, Color c) {
        return crear(t, c, g -> {
            g.draw(new RoundRectangle2D.Double(5, 11, 14, 10, 3, 3));
            g.draw(new Arc2D.Double(8, 3, 8, 12, 0, 180, Arc2D.OPEN));
            linea(g, 8, 9, 8, 11);
            linea(g, 16, 9, 16, 11);
        });
    }

    public static Icon buscar(int t, Color c) {
        return crear(t, c, g -> {
            g.draw(new Ellipse2D.Double(3.5, 3.5, 13, 13));
            linea(g, 14.5, 14.5, 20.5, 20.5);
        });
    }

    public static Icon filtro(int t, Color c) {
        return crear(t, c, g -> {
            Path2D.Double ruta = new Path2D.Double();
            ruta.moveTo(3, 4);
            ruta.lineTo(21, 4);
            ruta.lineTo(14, 12.5);
            ruta.lineTo(14, 20);
            ruta.lineTo(10, 18);
            ruta.lineTo(10, 12.5);
            ruta.closePath();
            g.draw(ruta);
        });
    }

    public static Icon check(int t, Color c) {
        return crear(t, c, g -> lineas(g, 4.5, 12.5, 10, 18, 19.5, 6.5));
    }

    public static Icon cruz(int t, Color c) {
        return crear(t, c, g -> {
            linea(g, 6, 6, 18, 18);
            linea(g, 18, 6, 6, 18);
        });
    }

    public static Icon reloj(int t, Color c) {
        return crear(t, c, g -> {
            g.draw(new Ellipse2D.Double(3, 3, 18, 18));
            lineas(g, 12, 7, 12, 12, 15.5, 14);
        });
    }

    public static Icon info(int t, Color c) {
        return crear(t, c, g -> {
            g.draw(new Ellipse2D.Double(3, 3, 18, 18));
            linea(g, 12, 8, 12.1, 8);
            linea(g, 12, 11.5, 12, 17);
        });
    }

    public static Icon entrar(int t, Color c) {
        return crear(t, c, g -> {
            lineas(g, 14, 4, 20, 4, 20, 20, 14, 20);
            linea(g, 4, 12, 15, 12);
            lineas(g, 11, 8, 15, 12, 11, 16);
        });
    }

    public static Icon escudo(int t, Color c) {
        return crear(t, c, g -> {
            Path2D.Double ruta = new Path2D.Double();
            ruta.moveTo(12, 3);
            ruta.lineTo(20, 6);
            ruta.lineTo(20, 12);
            ruta.curveTo(20, 17, 16, 20, 12, 22);
            ruta.curveTo(8, 20, 4, 17, 4, 12);
            ruta.lineTo(4, 6);
            ruta.closePath();
            g.draw(ruta);
            lineas(g, 8.5, 12, 11, 14.5, 15.5, 9.5);
        });
    }

    public static Icon lista(int t, Color c) {
        return crear(t, c, g -> {
            g.draw(new RoundRectangle2D.Double(4, 3, 16, 18, 4, 4));
            linea(g, 8, 9, 16, 9);
            linea(g, 8, 13, 16, 13);
            linea(g, 8, 17, 13, 17);
        });
    }

    public static Icon activas(int t, Color c) {
        return crear(t, c, g -> {
            g.draw(new Ellipse2D.Double(3, 3, 18, 18));
            g.draw(new Arc2D.Double(7, 7, 10, 10, 30, 270, Arc2D.OPEN));
            lineas(g, 15.5, 5.5, 17.5, 8.5, 13.5, 9);
        });
    }

    public static Icon casillero(int t, Color c) {
        return crear(t, c, g -> {
            g.draw(new RoundRectangle2D.Double(5, 3, 14, 18, 3, 3));
            linea(g, 12, 3, 12, 21);
            linea(g, 9, 12, 9.1, 12);
            linea(g, 15, 12, 15.1, 12);
        });
    }

    public static Icon carnet(int t, Color c) {
        return crear(t, c, g -> {
            g.draw(new RoundRectangle2D.Double(3, 5, 18, 14, 4, 4));
            g.draw(new Ellipse2D.Double(6.5, 9, 4, 4));
            linea(g, 13.5, 10, 18, 10);
            linea(g, 13.5, 14, 18, 14);
        });
    }

    /** Llave grande rellena (pantallas Entregar y Recibir llave). */
    public static Icon llaveGrande(int t, Color c) {
        return crear(t, c, g -> {
            g.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new Ellipse2D.Double(3.5, 11.5, 9, 9));
            lineas(g, 10.5, 12.5, 20, 3.5);
            lineas(g, 16, 7.5, 19, 10.5);
            lineas(g, 13.2, 10.2, 15.7, 12.7);
        });
    }
}
