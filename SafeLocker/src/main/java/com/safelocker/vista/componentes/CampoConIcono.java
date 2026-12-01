package com.safelocker.vista.componentes;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.CompoundBorder;
import javax.swing.border.LineBorder;
import javax.swing.text.JTextComponent;
import java.awt.BorderLayout;
import java.awt.Color;

/** Campo de texto con un icono a la izquierda dentro de un mismo borde redondeado (login). */
public class CampoConIcono extends JPanel {

    public CampoConIcono(Icon icono, JTextComponent campo) {
        super(new BorderLayout(4, 0));
        setBackground(Color.WHITE);
        setBorder(new CompoundBorder(new LineBorder(new Color(0xD5DBE8), 1, true),
                BorderFactory.createEmptyBorder(0, 12, 0, 6)));
        campo.setBorder(BorderFactory.createEmptyBorder(11, 6, 11, 6));
        // Campo opaco y con colores propios: si fuera transparente, el resaltado de selección y los
        // puntos de la contraseña se repintaban desalineados sobre el panel (error de diseño del login).
        campo.setOpaque(true);
        campo.setBackground(Color.WHITE);
        campo.setForeground(Estilo.TEXTO);
        campo.setCaretColor(Estilo.TEXTO);
        campo.setSelectionColor(new Color(0xCFE0FF));
        campo.setSelectedTextColor(Estilo.TEXTO);
        if (campo instanceof javax.swing.JPasswordField) {
            ((javax.swing.JPasswordField) campo).setEchoChar('\u25CF');   // ●
        }
        add(new JLabel(icono), BorderLayout.WEST);
        add(campo, BorderLayout.CENTER);
    }
}
