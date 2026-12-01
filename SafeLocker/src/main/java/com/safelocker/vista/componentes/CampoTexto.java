package com.safelocker.vista.componentes;

import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.text.JTextComponent;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Campos de texto con borde suave y texto de ayuda (placeholder). */
public final class CampoTexto {

    private CampoTexto() {
    }

    public static JTextField texto(String ayuda) {
        JTextField campo = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                dibujarAyuda(this, ayuda, g);
            }
        };
        estilizar(campo);
        return campo;
    }

    public static JPasswordField clave(String ayuda) {
        JPasswordField campo = new JPasswordField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                dibujarAyuda(this, ayuda, g);
            }
        };
        estilizar(campo);
        return campo;
    }

    public static void estilizar(JTextComponent campo) {
        campo.setFont(Estilo.fuente(13f));
        campo.setForeground(Estilo.TEXTO);
        campo.setBorder(new CompoundBorder(new LineBorder(new Color(0xD5DBE8), 1, true), new EmptyBorder(7, 10, 7, 10)));
    }

    private static void dibujarAyuda(JTextComponent campo, String ayuda, Graphics graficos) {
        if (ayuda == null || !campo.getText().isEmpty()) {
            return;
        }
        Graphics2D g = (Graphics2D) graficos.create();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(new Color(0x9AA3B2));
        g.setFont(campo.getFont());
        int y = (campo.getHeight() + g.getFontMetrics().getAscent() - g.getFontMetrics().getDescent()) / 2;
        g.drawString(ayuda, campo.getInsets().left, y);
        g.dispose();
    }
}
