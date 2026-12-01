package com.safelocker.vista;

import com.safelocker.vista.componentes.BotonColor;
import com.safelocker.vista.componentes.CampoTexto;
import com.safelocker.vista.componentes.Estilo;
import com.safelocker.vista.componentes.Iconos;
import com.safelocker.vista.componentes.PanelInformacionReserva;
import com.safelocker.vista.componentes.Tarjeta;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.time.Duration;

/** Módulo Recibir Llave: confirma la devolución y muestra el tiempo restante de la reserva. */
public class PanelRecibirLlave extends JPanel {

    private static final Color VERDE = new Color(0x2E9E3E);
    private static final Color ROJO = new Color(0xD92D3A);

    private final JTextField codigo = CampoTexto.texto("Ingrese código del estudiante");
    private final BotonColor buscar = new BotonColor("Buscar", Estilo.AZUL_BOTON, Iconos.buscar(18, Color.WHITE));
    private final PanelInformacionReserva informacion = new PanelInformacionReserva();
    private final BotonColor recibir = new BotonColor("Sí, recibir llave", new Color(0x1F5BE0), Iconos.check(18, Color.WHITE));
    private final JLabel mensaje = new JLabel();
    private final Tarjeta aviso = new Tarjeta(new BorderLayout(12, 0), 14);
    private static final String DENTRO = "dentro";
    private static final String FUERA = "fuera";
    private final java.awt.CardLayout cartasTiempo = new java.awt.CardLayout();
    private final Tarjeta tiempo = new Tarjeta(cartasTiempo, 12);
    private final JLabel tiempoTitulo = new JLabel("", SwingConstants.CENTER);
    private final JLabel tiempoSubtitulo = new JLabel("", SwingConstants.CENTER);
    private final JLabel tiempoValor = new JLabel("", SwingConstants.CENTER);
    private final JLabel fueraDelLimite = new JLabel("", SwingConstants.CENTER);

    public PanelRecibirLlave() {
        super(new BorderLayout(0, 16));
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(26, 32, 26, 32));

        add(Estilo.conFuente(new JLabel("Recibir Llave", Iconos.llave(30, Estilo.AZUL_SECCION), SwingConstants.LEFT),
                Estilo.negrita(28f), Estilo.AZUL_TITULO), BorderLayout.NORTH);
        ((JLabel) getComponent(0)).setIconTextGap(12);

        JPanel columnas = new JPanel(new GridBagLayout());
        columnas.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;

        JPanel izquierda = new JPanel(new BorderLayout(0, 16));
        izquierda.setOpaque(false);
        izquierda.add(tarjetaBusqueda(), BorderLayout.NORTH);
        izquierda.add(informacion, BorderLayout.CENTER);
        aviso.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        aviso.add(new JLabel(Iconos.info(22, Estilo.AZUL_SECCION)), BorderLayout.WEST);
        mensaje.setFont(Estilo.fuente(13f));
        mensaje.setForeground(Estilo.AZUL_SECCION);
        aviso.add(mensaje, BorderLayout.CENTER);
        aviso.setColores(new Color(0xEAF1FD), new Color(0xC9DAF7));
        izquierda.add(aviso, BorderLayout.SOUTH);
        c.gridx = 0;
        c.weightx = 0.52;
        c.insets = new Insets(0, 0, 0, 18);
        columnas.add(izquierda, c);

        c.gridx = 1;
        c.weightx = 0.48;
        c.insets = new Insets(0, 0, 0, 0);
        columnas.add(tarjetaRecepcion(), c);
        add(columnas, BorderLayout.CENTER);
        limpiar();
    }

    private Tarjeta tarjetaBusqueda() {
        Tarjeta tarjeta = new Tarjeta(new GridBagLayout());
        tarjeta.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(0, 0, 12, 0);
        tarjeta.add(Estilo.conFuente(new JLabel("Buscar Reserva Activa o Atrasada"), Estilo.negrita(15f), Estilo.AZUL_SECCION), c);
        c.gridy = 1;
        c.insets = new Insets(0, 0, 6, 0);
        tarjeta.add(Estilo.conFuente(new JLabel("Código del Estudiante:"), Estilo.negrita(13f), Estilo.TEXTO), c);
        c.gridy = 2;
        c.gridwidth = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 8, 10);
        tarjeta.add(codigo, c);
        c.gridx = 1;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        c.insets = new Insets(0, 0, 8, 0);
        tarjeta.add(buscar, c);
        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 2;
        c.insets = new Insets(0, 0, 0, 0);
        tarjeta.add(Estilo.conFuente(new JLabel("Ingrese el código del estudiante para consultar su reserva."),
                Estilo.fuente(12f), Estilo.TEXTO_SUAVE), c);
        return tarjeta;
    }

    private Tarjeta tarjetaRecepcion() {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(0, 8));
        tarjeta.setBorder(BorderFactory.createEmptyBorder(16, 22, 20, 22));
        tarjeta.add(Estilo.conFuente(new JLabel("Recibir Llave"), Estilo.negrita(15f), Estilo.AZUL_SECCION), BorderLayout.NORTH);

        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        centro.add(Box.createVerticalStrut(4));
        centro.add(alineado(Estilo.conFuente(new JLabel("¿El alumno devolvió la llave?"), Estilo.negrita(13.5f), Estilo.TEXTO)));
        centro.add(Box.createVerticalStrut(10));
        centro.add(alineado(new LlaveConCheck()));
        centro.add(Box.createVerticalStrut(10));
        recibir.setAlignmentX(CENTER_ALIGNMENT);
        recibir.setFont(Estilo.negrita(15f));
        recibir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        centro.add(recibir);
        centro.add(Box.createVerticalStrut(22));

        tiempo.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JPanel textos = new JPanel(new java.awt.GridLayout(3, 1, 0, 2));
        textos.setOpaque(false);
        tiempoTitulo.setFont(Estilo.fuente(16f));
        tiempoSubtitulo.setFont(Estilo.fuente(16f));
        tiempoValor.setFont(Estilo.negrita(34f));
        textos.add(tiempoTitulo);
        textos.add(tiempoSubtitulo);
        textos.add(tiempoValor);
        fueraDelLimite.setFont(Estilo.negrita(26f));
        fueraDelLimite.setForeground(ROJO);
        tiempo.add(textos, DENTRO);
        tiempo.add(fueraDelLimite, FUERA);
        tiempo.setAlignmentX(CENTER_ALIGNMENT);
        tiempo.setPreferredSize(new Dimension(300, 190));
        tiempo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));
        centro.add(tiempo);
        centro.add(Box.createVerticalGlue());
        tarjeta.add(centro, BorderLayout.CENTER);
        return tarjeta;
    }

    private static JPanel alineado(java.awt.Component componente) {
        JPanel panel = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 0, 0));
        panel.setOpaque(false);
        panel.add(componente);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, componente.getPreferredSize().height + 4));
        return panel;
    }

    // ---- API para el controlador ----

    public String getCodigo() { return codigo.getText(); }

    public void setAlBuscar(Runnable accion) {
        buscar.addActionListener(e -> accion.run());
        codigo.addActionListener(e -> accion.run());
    }

    public void setAlRecibir(Runnable accion) { recibir.addActionListener(e -> accion.run()); }

    public void mostrarReserva(FichaReserva ficha) {
        informacion.mostrar(ficha);
        recibir.setEnabled(true);
        mensaje.setText("<html>Esta reserva está <b>" + ficha.estado().replace('_', ' ') + "</b>. "
                + "Puede recibir la llave para finalizar la reserva.</html>");
    }

    /** Actualiza el cuadro de tiempo; si ya se acabó el plazo muestra RESERVA FUERA DEL LÍMITE en rojo. */
    public void mostrarTiempo(Duration restante) {
        if (restante.isNegative() || restante.isZero()) {
            tiempo.setColores(new Color(0xFDECEC), new Color(0xF2B8BC));
            fueraDelLimite.setText("<html><div style='text-align:center'>RESERVA FUERA<br>DEL LÍMITE</div></html>");
            cartasTiempo.show(tiempo, FUERA);
        } else {
            tiempo.setColores(new Color(0xEFF8F0), new Color(0xB9DDBE));
            tiempoTitulo.setText("Dentro del tiempo límite");
            tiempoSubtitulo.setText("para entrega. Tiempo restante:");
            tiempoTitulo.setForeground(Estilo.TEXTO);
            tiempoSubtitulo.setForeground(Estilo.TEXTO);
            tiempoValor.setText(formatear(restante));
            tiempoValor.setForeground(VERDE);
            cartasTiempo.show(tiempo, DENTRO);
        }
    }

    /** Tras recibir la llave: muestra la reserva ya FINALIZADA y bloquea otra recepción. */
    public void mostrarFinalizada(FichaReserva ficha) {
        informacion.mostrar(ficha);
        recibir.setEnabled(false);
        mensaje.setText("<html>La llave fue recibida. La reserva está <b>FINALIZADA</b>.</html>");
        tiempo.setColores(new Color(0xF4F6FA), Estilo.BORDE);
        limpiarTiempo();
    }

    private void limpiarTiempo() {
        tiempoTitulo.setText("");
        tiempoSubtitulo.setText("");
        tiempoValor.setText("");
        cartasTiempo.show(tiempo, DENTRO);
    }

    public void limpiar() {
        codigo.setText("");
        informacion.limpiar();
        recibir.setEnabled(false);
        mensaje.setText("Busca la reserva del alumno que devuelve la llave.");
        tiempo.setColores(new Color(0xF4F6FA), Estilo.BORDE);
        limpiarTiempo();
    }

    /** 12:35 min (menos de 1 hora), 05:12:09 h (menos de un día) o 1 d 03:12:09. */
    static String formatear(Duration d) {
        long segundos = d.getSeconds();
        long dias = segundos / 86400;
        long horas = (segundos % 86400) / 3600;
        long minutos = (segundos % 3600) / 60;
        long seg = segundos % 60;
        if (dias > 0) {
            return String.format("%d d %02d:%02d:%02d", dias, horas, minutos, seg);
        }
        if (horas > 0) {
            return String.format("%02d:%02d:%02d h", horas, minutos, seg);
        }
        return String.format("%02d:%02d min", minutos, seg);
    }

    /** Llave azul con una insignia verde de verificación. */
    private static class LlaveConCheck extends JLabel {
        LlaveConCheck() {
            super(Iconos.llaveGrande(90, new Color(0x2F6BE0)));
            setPreferredSize(new Dimension(130, 96));
        }

        @Override
        protected void paintComponent(Graphics graficos) {
            super.paintComponent(graficos);
            Graphics2D g = (Graphics2D) graficos.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int x = getWidth() - 44;
            int y = getHeight() - 46;
            g.setColor(Color.WHITE);
            g.fillOval(x, y, 38, 38);
            g.setColor(new Color(0xD8DEE9));
            g.drawOval(x, y, 38, 38);
            Iconos.check(22, VERDE).paintIcon(this, g, x + 8, y + 8);
            g.dispose();
        }
    }
}
