package com.locker.vista;

import com.locker.modelo.casillero.Casillero;
import com.locker.modelo.casillero.Sede;
import com.locker.modelo.casillero.Zona;
import com.locker.vista.componentes.BotonCasillero;
import com.locker.vista.componentes.BotonColor;
import com.locker.vista.componentes.CampoTexto;
import com.locker.vista.componentes.Estilo;
import com.locker.vista.componentes.Iconos;
import com.locker.vista.componentes.SelectorFecha;
import com.locker.vista.componentes.Tarjeta;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JProgressBar;
import com.locker.modelo.reserva.Reserva;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class PanelReservar extends JPanel {

    private final SelectorFecha fecha = new SelectorFecha(LocalDate.now());
    private final JComboBox<LocalTime> hora = new JComboBox<>();
    private final JComboBox<Zona> zona = new JComboBox<>();
    private final JComboBox<Integer> dias = new JComboBox<>();
    private final JTextField codigo = CampoTexto.texto("Código del estudiante (ej. U24310545)");
    private final BotonColor filtrar = new BotonColor("Filtrar disponibilidad", Estilo.MORADO, Iconos.filtro(18, Color.WHITE));

    private final JLabel tituloZona = Estilo.conFuente(new JLabel("Selecciona fecha, hora y zona"), Estilo.negrita(21f), Estilo.TEXTO);
    private final JLabel detalleZona = Estilo.conFuente(new JLabel(" "), Estilo.fuente(12f), Estilo.TEXTO_SUAVE);
    private final JLabel detalleDisponibles = Estilo.conFuente(new JLabel(" "), Estilo.fuente(12f), Estilo.TEXTO_SUAVE);
    private final JPanel mapa = new JPanel(new GridBagLayout());
    private final List<BotonCasillero> botones = new ArrayList<>();
    private BotonCasillero botonElegido;
    private String codigoElegido;
    private Runnable alElegir = () -> { };

    private final JLabel resEstudiante = Estilo.conFuente(new JLabel("-"), Estilo.negrita(24f), Estilo.AZUL_TITULO);
    private final JLabel resCodigo = valor();
    private final JLabel resFecha = valor();
    private final JLabel resDuracion = valor();
    private final JLabel resHora = valor();
    private final JLabel resCasillero = valor();
    private final BotonColor confirmar = new BotonColor("Confirmar reserva", Estilo.MORADO, Iconos.candado(18, Color.WHITE));
    private final Tarjeta exito = new Tarjeta(new BorderLayout(0, 8), 12);
    private final JLabel exitoMensaje = Estilo.conFuente(new JLabel(" ", SwingConstants.CENTER), Estilo.fuente(11.5f), Estilo.TEXTO);
    private final JProgressBar progresoCorreo = new JProgressBar();
    private boolean enviandoCorreo;

    public PanelReservar() {
        super(new BorderLayout());
        setBackground(Estilo.FONDO);

        for (int minutos = 7 * 60; minutos <= 22 * 60; minutos += 30) {
            hora.addItem(LocalTime.of(minutos / 60, minutos % 60));
        }
        hora.setSelectedItem(LocalTime.of(10, 0));
        hora.setFont(Estilo.fuente(13f));
        zona.setFont(Estilo.fuente(13f));
        for (int d = Reserva.DURACION_MINIMA_DIAS; d <= Reserva.DURACION_MAXIMA_DIAS; d++) {
            dias.addItem(d);
        }
        dias.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                return super.getListCellRendererComponent(l, v + (Integer.valueOf(1).equals(v) ? " día" : " días"), i, s, f);
            }
        });
        dias.setFont(Estilo.fuente(13f));

        fecha.setRango(LocalDate.now(), LocalDate.now().plusDays(Reserva.ANTICIPACION_MAXIMA_DIAS));

        JPanel contenido = new ContenidoAjustado();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setOpaque(false);
        contenido.setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));
        contenido.add(titulo());
        contenido.add(Box.createVerticalStrut(14));
        contenido.add(tarjetaFiltros());
        contenido.add(Box.createVerticalStrut(14));
        contenido.add(tarjetaResultado());
        contenido.add(Box.createVerticalStrut(14));
        contenido.add(tarjetaResumen());

        JScrollPane desplazamiento = new JScrollPane(contenido);
        desplazamiento.setBorder(null);
        desplazamiento.getViewport().setBackground(Estilo.FONDO);
        desplazamiento.getVerticalScrollBar().setUnitIncrement(16);
        add(desplazamiento, BorderLayout.CENTER);
        ocultarExito();
        habilitarConfirmar(false);
    }

    private static class ContenidoAjustado extends JPanel implements javax.swing.Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }

        @Override
        public int getScrollableUnitIncrement(java.awt.Rectangle r, int orientacion, int direccion) { return 16; }

        @Override
        public int getScrollableBlockIncrement(java.awt.Rectangle r, int orientacion, int direccion) { return 96; }

        @Override
        public boolean getScrollableTracksViewportWidth() { return true; }

        @Override
        public boolean getScrollableTracksViewportHeight() { return false; }
    }

    private static JLabel valor() {
        return Estilo.conFuente(new JLabel("-"), Estilo.fuente(13f), Estilo.TEXTO);
    }

    private JPanel titulo() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panel.setOpaque(false);
        panel.add(new JLabel(Iconos.calendario(30, Estilo.AZUL_SECCION)));
        panel.add(Estilo.conFuente(new JLabel("Reservar casillero"), Estilo.negrita(26f), Estilo.AZUL_TITULO));
        panel.setAlignmentX(LEFT_ALIGNMENT);
        return panel;
    }

    private Tarjeta tarjetaFiltros() {
        Tarjeta tarjeta = new Tarjeta(new GridBagLayout(), 14);
        tarjeta.setBorder(BorderFactory.createEmptyBorder(14, 18, 12, 18));
        tarjeta.setAlignmentX(LEFT_ALIGNMENT);
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        String[] titulos = {"Fecha de reserva:", "Hora:", "Duración:", "Zona:", "Código del estudiante:"};
        java.awt.Component[] campos = {fecha, hora, dias, zona, codigo};
        double[] pesos = {0.21, 0.13, 0.12, 0.16, 0.22};
        for (int i = 0; i < titulos.length; i++) {
            c.gridx = i;
            c.gridy = 0;
            c.weightx = pesos[i];
            c.insets = new Insets(0, 0, 4, 14);
            tarjeta.add(Estilo.conFuente(new JLabel(titulos[i]), Estilo.negrita(12f), Estilo.TEXTO), c);
            c.gridy = 1;
            c.insets = new Insets(0, 0, 0, 14);
            tarjeta.add(campos[i], c);
        }
        c.gridx = 5;
        c.gridy = 1;
        c.weightx = 0.16;
        c.insets = new Insets(0, 4, 0, 0);
        tarjeta.add(filtrar, c);
        c.gridx = 0;
        c.gridy = 2;
        c.gridwidth = 5;
        c.insets = new Insets(8, 0, 0, 0);
        tarjeta.add(Estilo.conFuente(new JLabel("Elige fecha, hora y zona; luego selecciona un casillero disponible.",
                Iconos.info(14, Estilo.AZUL_SECCION), SwingConstants.LEFT), Estilo.fuente(11.5f), Estilo.AZUL_SECCION), c);
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, tarjeta.getPreferredSize().height));
        return tarjeta;
    }

    private Tarjeta tarjetaResultado() {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(0, 8), 14);
        tarjeta.setBorder(BorderFactory.createEmptyBorder(12, 18, 14, 18));
        tarjeta.setAlignmentX(LEFT_ALIGNMENT);

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);
        JPanel izquierda = new JPanel(new GridLayout(4, 1, 0, 0));
        izquierda.setOpaque(false);
        izquierda.add(Estilo.conFuente(new JLabel("Resultado de búsqueda"), Estilo.negrita(12f), Estilo.MORADO));
        izquierda.add(tituloZona);
        izquierda.add(detalleZona);
        izquierda.add(detalleDisponibles);
        cabecera.add(izquierda, BorderLayout.WEST);
        cabecera.add(leyenda(), BorderLayout.EAST);
        tarjeta.add(cabecera, BorderLayout.NORTH);

        mapa.setOpaque(false);
        tarjeta.add(mapa, BorderLayout.CENTER);
        tarjeta.setPreferredSize(new Dimension(100, 330));
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 330));
        return tarjeta;
    }

    private JPanel leyenda() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 10));
        panel.setOpaque(false);
        panel.add(itemLeyenda(Estilo.CASILLERO_DISPONIBLE, "Disponible"));
        panel.add(itemLeyenda(Estilo.CASILLERO_PENDIENTE, "Pendiente"));
        panel.add(itemLeyenda(Estilo.CASILLERO_OCUPADO, "Ocupado"));
        panel.add(itemLeyenda(Estilo.CASILLERO_ATRASADO, "Atrasado"));
        panel.add(itemLeyenda(Estilo.CASILLERO_SELECCIONADO, "Seleccionado"));
        return panel;
    }

    private JLabel itemLeyenda(Color color, String texto) {
        JLabel etiqueta = Estilo.conFuente(new JLabel(texto), Estilo.fuente(14f), Estilo.TEXTO);
        etiqueta.setIcon(new javax.swing.Icon() {
            @Override
            public void paintIcon(java.awt.Component c, java.awt.Graphics g, int x, int y) {
                g.setColor(color);
                g.fillRoundRect(x, y, 18, 18, 4, 4);
            }

            @Override
            public int getIconWidth() { return 18; }

            @Override
            public int getIconHeight() { return 18; }
        });
        etiqueta.setIconTextGap(8);
        return etiqueta;
    }

    private Tarjeta tarjetaResumen() {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(18, 0), 14);
        tarjeta.setBorder(BorderFactory.createEmptyBorder(12, 18, 14, 18));
        tarjeta.setAlignmentX(LEFT_ALIGNMENT);

        JPanel izquierda = new JPanel(new BorderLayout(0, 8));
        izquierda.setOpaque(false);
        izquierda.add(Estilo.conFuente(new JLabel("Resumen de búsqueda"), Estilo.negrita(15f), Estilo.MORADO), BorderLayout.NORTH);

        Tarjeta detalle = new Tarjeta(new GridBagLayout(), 8);
        detalle.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.insets = new Insets(0, 0, 6, 0);
        detalle.add(Estilo.conFuente(new JLabel("Resumen de la Reserva"), Estilo.negrita(13f), Estilo.AZUL_SECCION), c);
        c.gridy = 1;
        c.insets = new Insets(0, 0, 8, 0);
        detalle.add(resEstudiante, c);
        c.gridwidth = 1;
        String[] nombres = {"Código:", "Fecha:", "Hora:", "Duración:", "Casillero:"};
        JLabel[] valores = {resCodigo, resFecha, resHora, resDuracion, resCasillero};
        for (int i = 0; i < nombres.length; i++) {
            c.gridy = i + 2;
            c.gridx = 0;
            c.insets = new Insets(2, 0, 2, 22);
            detalle.add(Estilo.conFuente(new JLabel(nombres[i]), Estilo.negrita(12f), Estilo.TEXTO), c);
            c.gridx = 1;
            detalle.add(valores[i], c);
        }
        c.gridx = 0;
        c.gridy = 7;
        c.gridwidth = 2;
        c.weighty = 1;
        detalle.add(new JPanel() {{ setOpaque(false); }}, c);

        Tarjeta importante = new Tarjeta(new BorderLayout(0, 6), 8);
        importante.setColores(new Color(0xFFF7E3), new Color(0xF2DDA6));
        importante.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        importante.add(Estilo.conFuente(new JLabel("Importante", Iconos.info(16, new Color(0xC2620A)), SwingConstants.LEFT),
                Estilo.negrita(13f), new Color(0xC2620A)), BorderLayout.NORTH);
        JLabel avisos = Estilo.conFuente(new JLabel("<html>• Tienes 15 minutos para recoger tu llave.<br>"
                + "• Si no recoges la llave en ese tiempo, la reserva será cancelada.</html>"),
                Estilo.fuente(12f), new Color(0x7A4A0A));
        avisos.setVerticalAlignment(SwingConstants.TOP);
        importante.add(avisos, BorderLayout.CENTER);

        JPanel centro = new JPanel(new GridLayout(1, 2, 14, 0));
        centro.setOpaque(false);
        centro.add(detalle);
        centro.add(importante);
        izquierda.add(centro, BorderLayout.CENTER);
        izquierda.add(Estilo.conFuente(new JLabel("<html>Se creará una reserva en estado <b>PENDIENTE</b>.</html>",
                Iconos.reloj(18, Estilo.TEXTO_SUAVE), SwingConstants.CENTER), Estilo.fuente(12.5f), Estilo.TEXTO_SUAVE), BorderLayout.SOUTH);
        tarjeta.add(izquierda, BorderLayout.CENTER);

        JPanel derecha = new JPanel(new BorderLayout(0, 10));
        derecha.setOpaque(false);
        derecha.setPreferredSize(new Dimension(260, 100));
        JPanel arriba = new JPanel();
        arriba.setOpaque(false);
        arriba.setLayout(new BoxLayout(arriba, BoxLayout.Y_AXIS));
        confirmar.setAlignmentX(CENTER_ALIGNMENT);
        confirmar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        arriba.add(Box.createVerticalStrut(2));
        arriba.add(confirmar);
        arriba.add(Box.createVerticalStrut(6));
        JLabel ayuda = Estilo.conFuente(new JLabel("<html><div style='text-align:center'>Confirme la identidad del alumno y la disponibilidad antes de reservar.</div></html>",
                SwingConstants.CENTER), Estilo.fuente(11.5f), Estilo.MORADO);
        ayuda.setAlignmentX(CENTER_ALIGNMENT);
        ayuda.setPreferredSize(new Dimension(240, 40));
        ayuda.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        arriba.add(ayuda);
        derecha.add(arriba, BorderLayout.NORTH);

        // aviso del correo: título, mensaje y barra de progreso indeterminada
        exito.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        exito.add(Estilo.conFuente(new JLabel("Reserva exitosa", SwingConstants.CENTER), Estilo.negrita(16f), Estilo.TEXTO),
                BorderLayout.NORTH);
        exitoMensaje.setPreferredSize(new Dimension(220, 62));
        exito.add(exitoMensaje, BorderLayout.CENTER);
        progresoCorreo.setIndeterminate(true);
        progresoCorreo.setPreferredSize(new Dimension(100, 8));
        exito.add(progresoCorreo, BorderLayout.SOUTH);
        JPanel espacioExito = new JPanel(new BorderLayout());
        espacioExito.setOpaque(false);
        espacioExito.add(exito, BorderLayout.NORTH);
        derecha.add(espacioExito, BorderLayout.CENTER);
        tarjeta.add(derecha, BorderLayout.EAST);
        return tarjeta;
    }

    public LocalDate getFecha() { return fecha.getFecha(); }

    public int getDias() { return (Integer) dias.getSelectedItem(); }

    public LocalTime getHora() { return (LocalTime) hora.getSelectedItem(); }

    public Zona getZona() { return (Zona) zona.getSelectedItem(); }

    public String getCodigoEstudiante() { return codigo.getText(); }

    public String getCodigoCasillero() { return codigoElegido; }

    public void setZonas(List<Zona> zonas) {
        zonas.forEach(zona::addItem);
    }

    public void setAlFiltrar(Runnable accion) {
        filtrar.addActionListener(e -> accion.run());
        codigo.addActionListener(e -> {
            if (!enviandoCorreo) {
                accion.run();
            }
        });
    }

    public void setAlConfirmar(Runnable accion) { confirmar.addActionListener(e -> accion.run()); }

    public void setAlElegirCasillero(Runnable accion) { this.alElegir = accion; }

    public void mostrarMapa(Sede sede, Zona zonaConsultada) {
        mapa.removeAll();
        botones.clear();
        botonElegido = null;
        codigoElegido = null;

        tituloZona.setText(zonaConsultada.getNombre() + " — " + zonaConsultada.contarTotal() + " casilleros");
        detalleZona.setText("Distribución: " + zonaConsultada.getFilas() + " filas x " + zonaConsultada.getColumnas() + " columnas");
        detalleDisponibles.setText(zonaConsultada.contarDisponibles() + " disponibles en la zona  ·  "
                + sede.getNombre() + ": " + sede.contarDisponibles() + " de " + sede.contarTotal());

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 3, 3, 3);
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        for (int fila = 0; fila < zonaConsultada.getFilas(); fila++) {
            c.gridy = fila;
            c.gridx = 0;
            c.weightx = 0;
            JLabel letra = Estilo.conFuente(new JLabel(String.valueOf((char) ('A' + fila)), SwingConstants.CENTER),
                    Estilo.negrita(13f), Estilo.TEXTO);
            letra.setPreferredSize(new Dimension(22, 30));
            mapa.add(letra, c);
        }
        c.weightx = 1;
        for (Casillero casillero : zonaConsultada.getCasilleros()) {
            BotonCasillero boton = new BotonCasillero(casillero.getCodigo(), casillero.getEstado().getTipo());
            boton.setPreferredSize(new Dimension(34, 30));
            boton.addActionListener(e -> elegir(boton, casillero));
            botones.add(boton);
            c.gridy = casillero.getFila();
            c.gridx = casillero.getColumna() + 1;
            mapa.add(boton, c);
        }
        mapa.revalidate();
        mapa.repaint();
        alElegir.run();
    }

    private void elegir(BotonCasillero boton, Casillero casillero) {
        if (!boton.esSeleccionable()) {
            return;
        }
        if (botonElegido != null) {
            botonElegido.setSeleccionado(false);
        }
        botonElegido = boton;
        codigoElegido = casillero.getCodigo();
        boton.setSeleccionado(true);
        alElegir.run();
    }

    public void mostrarResumen(String estudiante, String codigoEstudiante, String dia, String horaTexto,
                               String duracion, String casillero) {
        resEstudiante.setText(estudiante);
        resCodigo.setText(codigoEstudiante);
        resFecha.setText(dia);
        resHora.setText(horaTexto);
        resDuracion.setText(duracion);
        resCasillero.setText(casillero);
    }

    public void habilitarConfirmar(boolean habilitar) {
        confirmar.setEnabled(habilitar && !enviandoCorreo);
    }

    // reserva hecha: se muestra el avance (indeterminado, SMTP no informa porcentaje) y no se permite otra reserva
    public void mostrarEnviando(String correo) {
        enviandoCorreo = true;
        filtrar.setEnabled(false);
        confirmar.setEnabled(false);
        progresoCorreo.setVisible(true);
        mostrarMensajeCorreo("Reserva registrada. Enviando correo a " + correo + "...");
    }

    public void mostrarCorreoEnviado(String correo) {
        terminarEnvio("Correo enviado a " + correo);
    }

    public void mostrarCorreoFallido(String motivo) {
        terminarEnvio("No se pudo enviar el correo (" + motivo + "). La reserva sí quedó registrada.");
    }

    private void terminarEnvio(String mensaje) {
        enviandoCorreo = false;
        progresoCorreo.setVisible(false);
        filtrar.setEnabled(true);
        confirmar.setEnabled(codigoElegido != null);
        mostrarMensajeCorreo(mensaje);
    }

    private void mostrarMensajeCorreo(String mensaje) {
        exitoMensaje.setText("<html><div style='text-align:center'>" + mensaje + "</div></html>");
        exito.setVisible(true);
        exito.revalidate();
    }

    public void ocultarExito() {
        exito.setVisible(false);
    }

    public void limpiarSeleccion() {
        botonElegido = null;
        codigoElegido = null;
    }
}
