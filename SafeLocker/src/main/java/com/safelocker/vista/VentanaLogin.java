package com.safelocker.vista;

import com.safelocker.vista.componentes.BotonColor;
import com.safelocker.vista.componentes.CampoConIcono;
import com.safelocker.vista.componentes.CampoTexto;
import com.safelocker.vista.componentes.Estilo;
import com.safelocker.vista.componentes.Iconos;
import com.safelocker.vista.componentes.LogoLocker;
import com.safelocker.vista.componentes.Tarjeta;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;

/** Pantalla de inicio de sesión (usuario = DNI del empleado). */
public class VentanaLogin extends JFrame {

    private final JTextField dni = CampoTexto.texto("Usuario (DNI)");
    private final JPasswordField clave = CampoTexto.clave("Contraseña");
    private final BotonColor ingresar = new BotonColor("Iniciar Sesión", Estilo.AZUL_BOTON, Iconos.entrar(20, Color.WHITE));

    public VentanaLogin() {
        super("SafeLocker - Iniciar sesión");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(760, 640));
        setSize(980, 700);
        setLocationRelativeTo(null);

        JPanel fondo = new Fondo();
        fondo.setLayout(new GridBagLayout());

        Tarjeta tarjeta = new Tarjeta(null, 24);
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setPreferredSize(new Dimension(410, 520));
        tarjeta.setBorder(javax.swing.BorderFactory.createEmptyBorder(26, 36, 24, 36));

        LogoLocker logo = new LogoLocker(false, 170, 195);
        logo.setAlignmentX(CENTER_ALIGNMENT);
        tarjeta.add(logo);
        tarjeta.add(Box.createVerticalStrut(18));
        tarjeta.add(centrado("¡Bienvenido!", Estilo.negrita(22f), Estilo.AZUL_TITULO));
        tarjeta.add(Box.createVerticalStrut(2));
        tarjeta.add(centrado("Inicia sesión para continuar", Estilo.fuente(12f), Estilo.TEXTO_SUAVE));
        tarjeta.add(Box.createVerticalStrut(18));
        tarjeta.add(new CampoConIcono(Iconos.usuario(20, Estilo.AZUL_SECCION), dni));
        tarjeta.add(Box.createVerticalStrut(12));
        tarjeta.add(new CampoConIcono(Iconos.candado(20, Estilo.AZUL_SECCION), clave));
        tarjeta.add(Box.createVerticalStrut(16));
        ingresar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        ingresar.setAlignmentX(CENTER_ALIGNMENT);
        ingresar.setFont(Estilo.negrita(15f));
        tarjeta.add(ingresar);
        tarjeta.add(Box.createVerticalStrut(18));
        JLabel seguro = Estilo.conFuente(new JLabel("Acceso seguro al sistema", Iconos.escudo(18, Estilo.AZUL_SECCION),
                SwingConstants.CENTER), Estilo.fuente(12f), Estilo.TEXTO_SUAVE);
        seguro.setAlignmentX(CENTER_ALIGNMENT);
        tarjeta.add(seguro);
        for (java.awt.Component c : tarjeta.getComponents()) {
            if (c instanceof CampoConIcono) {
                ((CampoConIcono) c).setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            }
        }
        fondo.add(tarjeta);
        setContentPane(fondo);
    }

    private JLabel centrado(String texto, java.awt.Font fuente, Color color) {
        JLabel etiqueta = Estilo.conFuente(new JLabel(texto), fuente, color);
        etiqueta.setAlignmentX(CENTER_ALIGNMENT);
        return etiqueta;
    }

    public String getDni() { return dni.getText(); }

    public String getClave() { return new String(clave.getPassword()); }

    public void limpiarClave() {
        clave.setText("");
        clave.requestFocusInWindow();
    }

    public void setAlIngresar(Runnable accion) {
        ingresar.addActionListener(e -> accion.run());
        dni.addActionListener(e -> accion.run());
        clave.addActionListener(e -> accion.run());
    }

    /** Fondo claro con círculos y puntos decorativos como en el diseño. */
    private static class Fondo extends JPanel {
        @Override
        protected void paintComponent(Graphics graficos) {
            Graphics2D g = (Graphics2D) graficos.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setPaint(new GradientPaint(0, 0, new Color(0xEDF1FB), getWidth(), getHeight(), new Color(0xF7F9FE)));
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(new Color(0xD9E3F8));
            g.fill(new Ellipse2D.Double(-120, getHeight() * 0.25, 420, 420));
            g.setColor(new Color(0xE6ECF9));
            g.fill(new Ellipse2D.Double(getWidth() - 330, -90, 330, 280));
            g.fill(new Ellipse2D.Double(getWidth() * 0.62, getHeight() - 150, 300, 300));
            g.setColor(new Color(0x9DB6EA));
            for (int x = 0; x < 6; x++) {
                for (int y = 0; y < 6; y++) {
                    g.fillOval(getWidth() - 190 + x * 18, 40 + y * 18, 3, 3);
                    g.fillOval(40 + x * 18, getHeight() - 150 + y * 18, 3, 3);
                }
            }
            g.setColor(new Color(0xA9C1F0));
            g.drawLine(getWidth() - 260, getHeight() - 20, getWidth() - 40, getHeight() - 250);
            g.drawLine(getWidth() - 230, getHeight() - 10, getWidth() - 20, getHeight() - 220);
            g.dispose();
        }
    }
}
