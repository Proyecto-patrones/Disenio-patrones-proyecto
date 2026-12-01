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
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;

/** Módulo Entregar Llave: busca la reserva pendiente, entrega la llave o cancela la reserva. */
public class PanelEntregarLlave extends JPanel {

    private final JTextField codigo = CampoTexto.texto("Ingrese código del estudiante");
    private final BotonColor buscar = new BotonColor("Buscar", Estilo.AZUL_BOTON, Iconos.buscar(18, Color.WHITE));
    private final PanelInformacionReserva informacion = new PanelInformacionReserva();
    private final BotonColor entregar = new BotonColor("Sí, entregar llave", new Color(0x1F5BE0));
    private final BotonColor cancelar = new BotonColor("Cancelar Reserva", Estilo.ROJO_SUAVE);

    public PanelEntregarLlave() {
        super(new BorderLayout(0, 16));
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(26, 32, 26, 32));

        add(Estilo.conFuente(new JLabel("Entregar Llave"), Estilo.negrita(28f), Estilo.AZUL_TITULO), BorderLayout.NORTH);

        JPanel columnas = new JPanel(new GridBagLayout());
        columnas.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.gridy = 0;

        JPanel izquierda = new JPanel(new BorderLayout(0, 16));
        izquierda.setOpaque(false);
        izquierda.add(tarjetaBusqueda(), BorderLayout.NORTH);
        izquierda.add(informacion, BorderLayout.CENTER);
        c.gridx = 0;
        c.weightx = 0.52;
        c.insets = new Insets(0, 0, 0, 18);
        columnas.add(izquierda, c);

        JPanel derecha = new JPanel(new GridLayout(2, 1, 0, 16));
        derecha.setOpaque(false);
        derecha.add(tarjetaEntrega());
        derecha.add(tarjetaCancelar());
        c.gridx = 1;
        c.weightx = 0.48;
        c.insets = new Insets(0, 0, 0, 0);
        columnas.add(derecha, c);
        add(columnas, BorderLayout.CENTER);

        Tarjeta aviso = new Tarjeta(new BorderLayout(12, 0), 14);
        aviso.setColores(new Color(0xEAF1FD), new Color(0xC9DAF7));
        aviso.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        aviso.add(new JLabel(Iconos.llave(22, Estilo.AZUL_SECCION)), BorderLayout.WEST);
        aviso.add(Estilo.conFuente(new JLabel("<html>Al entregar la llave, la reserva pasará a estado <b>ACTIVA</b>.</html>"),
                Estilo.fuente(14f), Estilo.AZUL_SECCION));
        add(aviso, BorderLayout.SOUTH);
        habilitarAcciones(false);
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
        tarjeta.add(Estilo.conFuente(new JLabel("Buscar Reserva Pendiente"), Estilo.negrita(15f), Estilo.AZUL_SECCION), c);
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

    private Tarjeta tarjetaEntrega() {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(0, 8));
        tarjeta.setBorder(BorderFactory.createEmptyBorder(16, 22, 18, 22));
        tarjeta.add(Estilo.conFuente(new JLabel("Entregar Llave"), Estilo.negrita(15f), Estilo.AZUL_SECCION), BorderLayout.NORTH);
        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        centro.add(Box.createVerticalGlue());
        centro.add(centrar(Estilo.conFuente(new JLabel("¿Entregaste la llave al alumno?"), Estilo.fuente(15f), Estilo.TEXTO)));
        centro.add(Box.createVerticalStrut(10));
        centro.add(centrar(new JLabel(Iconos.llaveGrande(86, new Color(0xF2B53A)))));
        centro.add(Box.createVerticalStrut(10));
        entregar.setAlignmentX(CENTER_ALIGNMENT);
        entregar.setFont(Estilo.negrita(15f));
        entregar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        centro.add(entregar);
        centro.add(Box.createVerticalGlue());
        tarjeta.add(centro, BorderLayout.CENTER);
        return tarjeta;
    }

    private Tarjeta tarjetaCancelar() {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(0, 8));
        tarjeta.setBorder(BorderFactory.createEmptyBorder(16, 22, 18, 22));
        tarjeta.add(Estilo.conFuente(new JLabel("Cancelar Reserva"), Estilo.negrita(16f), Estilo.TEXTO), BorderLayout.NORTH);
        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        centro.add(Box.createVerticalGlue());
        centro.add(centrar(new CirculoCruz()));
        centro.add(Box.createVerticalStrut(12));
        cancelar.setAlignmentX(CENTER_ALIGNMENT);
        cancelar.setFont(Estilo.fuente(14f));
        cancelar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        centro.add(cancelar);
        centro.add(Box.createVerticalGlue());
        tarjeta.add(centro, BorderLayout.CENTER);
        return tarjeta;
    }

    private static JPanel centrar(java.awt.Component componente) {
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

    public void setAlEntregar(Runnable accion) { entregar.addActionListener(e -> accion.run()); }

    public void setAlCancelar(Runnable accion) { cancelar.addActionListener(e -> accion.run()); }

    public void mostrarReserva(FichaReserva ficha) {
        informacion.mostrar(ficha);
        habilitarAcciones(true);
    }

    public void limpiar() {
        codigo.setText("");
        informacion.limpiar();
        habilitarAcciones(false);
    }

    private void habilitarAcciones(boolean habilitar) {
        entregar.setEnabled(habilitar);
        cancelar.setEnabled(habilitar);
    }

    /** Círculo rosado con una X roja (tarjeta Cancelar Reserva). */
    private static class CirculoCruz extends JLabel {
        CirculoCruz() {
            super(Iconos.cruz(40, new Color(0xB3202A)), SwingConstants.CENTER);
            setPreferredSize(new Dimension(80, 80));
        }

        @Override
        protected void paintComponent(Graphics graficos) {
            Graphics2D g = (Graphics2D) graficos.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(0xF8C9CC));
            g.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
            g.dispose();
            super.paintComponent(graficos);
        }
    }
}
