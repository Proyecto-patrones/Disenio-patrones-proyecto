package com.locker.vista;

import com.locker.modelo.reserva.CampoReserva;
import com.locker.modelo.reserva.ConsultaReservas;
import com.locker.modelo.reserva.TipoReserva;
import com.locker.vista.componentes.BotonColor;
import com.locker.vista.componentes.CampoTexto;
import com.locker.vista.componentes.Estilo;
import com.locker.vista.componentes.Iconos;
import com.locker.vista.componentes.TablaEstilo;
import com.locker.vista.componentes.Tarjeta;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.util.List;
import java.util.function.IntConsumer;

public class PanelInicio extends JPanel {

    private final JLabel bienvenida = Estilo.conFuente(new JLabel("Bienvenido"), Estilo.negrita(28f), Estilo.AZUL_TITULO);
    private final JLabel fecha = Estilo.conFuente(new JLabel("", SwingConstants.CENTER), Estilo.negrita(16f), Estilo.TEXTO);
    private final JLabel pendientes = numero(new Color(0xF28A1B));
    private final JLabel activas = numero(new Color(0x2E9E3E));
    private final JLabel atrasadas = numero(new Color(0x6A3FD6));
    private final DefaultTableModel modelo = new DefaultTableModel(new String[]{"N°", "Hora", "Duración", "Estudiante", "Casillero", "Estado"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) { return false; }
    };

    private final JLabel tituloTabla = Estilo.conFuente(new JLabel(TipoReserva.PENDIENTES.titulo()), Estilo.negrita(17f), Estilo.AZUL_TITULO);
    private final JComboBox<TipoReserva> tipo = combo(TipoReserva.values());
    private final JTextField busqueda = CampoTexto.texto("Buscar...");
    private final JComboBox<CampoReserva> orden = combo(CampoReserva.ordenables().toArray(new CampoReserva[0]));
    private final JComboBox<CampoReserva> filtro = combo(CampoReserva.values());
    private final BotonColor buscar = new BotonColor("Buscar", Estilo.AZUL_BOTON, Iconos.buscar(16, Color.WHITE));
    private final BotonColor alInicio = botonPagina("«  Ir al inicio");
    private final BotonColor anterior = botonPagina("‹  Anterior");
    private final BotonColor siguiente = botonPagina("Siguiente  ›");
    private final BotonColor alFinal = botonPagina("Ir al final  »");
    private final JTextField campoPagina = CampoTexto.texto(null);
    private final JLabel totalPaginas = Estilo.conFuente(new JLabel("/ 1"), Estilo.fuente(13f), Estilo.TEXTO);
    private IntConsumer alIrAPagina = pagina -> { };
    private int paginaActual = 1;
    private int paginasTotales = 1;

    {
        busqueda.setPreferredSize(new Dimension(230, 34));
    }

    public PanelInicio() {
        super(new BorderLayout(0, 12));
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(18, 32, 18, 32));

        JPanel saludo = new JPanel(new GridLayout(2, 1, 0, 2));
        saludo.setOpaque(false);
        saludo.add(bienvenida);
        saludo.add(Estilo.conFuente(new JLabel("Gestiona las reservas de casilleros"), Estilo.fuente(14f), Estilo.TEXTO_SUAVE));
        Tarjeta cajaFecha = new Tarjeta(new BorderLayout(), 12);
        cajaFecha.setBorder(BorderFactory.createEmptyBorder(14, 30, 14, 30));
        cajaFecha.add(fecha);
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);
        cabecera.add(saludo, BorderLayout.WEST);
        JPanel derecha = new JPanel(new BorderLayout());
        derecha.setOpaque(false);
        derecha.add(cajaFecha, BorderLayout.NORTH);
        cabecera.add(derecha, BorderLayout.EAST);

        JPanel resumen = new JPanel(new GridLayout(1, 3, 28, 0));
        resumen.setOpaque(false);
        resumen.add(tarjetaResumen("Reservas<br>Pendientes", pendientes, Iconos.lista(40, new Color(0xF28A1B))));
        resumen.add(tarjetaResumen("Reservas<br>Activas", activas, Iconos.activas(40, new Color(0x2E9E3E))));
        resumen.add(tarjetaResumen("Reservas<br>Atrasadas", atrasadas, Iconos.calendario(40, new Color(0x6A3FD6))));

        JPanel arriba = new JPanel(new BorderLayout(0, 12));
        arriba.setOpaque(false);
        arriba.add(cabecera, BorderLayout.NORTH);
        arriba.add(resumen, BorderLayout.CENTER);
        add(arriba, BorderLayout.NORTH);

        orden.setSelectedItem(CampoReserva.HORA);
        filtro.setSelectedItem(CampoReserva.ESTUDIANTE);
        add(tarjetaReservas(), BorderLayout.CENTER);
        configurarPaginacion();
    }

    private Tarjeta tarjetaReservas() {
        JTable tabla = new JTable(modelo);
        TablaEstilo.aplicar(tabla);
        tabla.setRowHeight(28);
        tabla.getTableHeader().setPreferredSize(new Dimension(0, 32));
        tabla.setRowSelectionAllowed(false);
        tabla.getColumnModel().getColumn(0).setMaxWidth(70);
        tabla.getColumnModel().getColumn(2).setMaxWidth(130);
        tabla.getColumnModel().getColumn(5).setCellRenderer(new RenderizadorEtiquetaEstado());
        JScrollPane desplazamiento = new JScrollPane(tabla);
        desplazamiento.setBorder(BorderFactory.createLineBorder(new Color(0xD3DAEA)));
        desplazamiento.getViewport().setBackground(Color.WHITE);

        JPanel encabezado = new JPanel();
        encabezado.setLayout(new BoxLayout(encabezado, BoxLayout.Y_AXIS));
        encabezado.setOpaque(false);
        encabezado.add(fila(new JLabel(Iconos.lista(26, Estilo.AZUL_TITULO)), tituloTabla));
        encabezado.add(fila(etiqueta("Tipo de reserva:"), tipo));
        encabezado.add(fila(busqueda, etiqueta("Buscar por:"), filtro, Box.createHorizontalStrut(14),
                etiqueta("Ordenar por:"), orden, buscar));

        JPanel paginacion = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        paginacion.setOpaque(false);
        paginacion.add(alInicio);
        paginacion.add(anterior);
        paginacion.add(etiqueta("Página:"));
        paginacion.add(campoPagina);
        paginacion.add(totalPaginas);
        paginacion.add(siguiente);
        paginacion.add(alFinal);

        Tarjeta tarjeta = new Tarjeta(new BorderLayout(0, 10), 16);
        tarjeta.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        tarjeta.add(encabezado, BorderLayout.NORTH);
        tarjeta.add(desplazamiento, BorderLayout.CENTER);
        tarjeta.add(paginacion, BorderLayout.SOUTH);
        return tarjeta;
    }

    private void configurarPaginacion() {
        campoPagina.setHorizontalAlignment(SwingConstants.CENTER);
        campoPagina.setText("1");
        campoPagina.setPreferredSize(new Dimension(54, 34));
        alInicio.addActionListener(e -> alIrAPagina.accept(1));
        anterior.addActionListener(e -> alIrAPagina.accept(paginaActual - 1));
        siguiente.addActionListener(e -> alIrAPagina.accept(paginaActual + 1));
        alFinal.addActionListener(e -> alIrAPagina.accept(paginasTotales));
        campoPagina.addActionListener(e -> irAPaginaEscrita());
    }

    private void irAPaginaEscrita() {
        try {
            alIrAPagina.accept(Integer.parseInt(campoPagina.getText().trim()));
        } catch (NumberFormatException e) {
            campoPagina.setText(String.valueOf(paginaActual));
        }
    }

    private static <T> JComboBox<T> combo(T[] valores) {
        JComboBox<T> combo = new JComboBox<>(valores);
        combo.setFont(Estilo.fuente(13f));
        combo.setPreferredSize(new Dimension(Math.max(120, combo.getPreferredSize().width + 10), 34));
        return combo;
    }

    private static BotonColor botonPagina(String texto) {
        BotonColor boton = new BotonColor(texto, new Color(0xDCE7FB));
        boton.setForeground(Estilo.AZUL_BOTON);
        return boton;
    }

    private static JLabel etiqueta(String texto) {
        return Estilo.conFuente(new JLabel(texto), Estilo.negrita(12.5f), Estilo.AZUL_TITULO);
    }

    private static JPanel fila(Component... componentes) {
        JPanel fila = new JPanel();
        fila.setLayout(new BoxLayout(fila, BoxLayout.X_AXIS));
        fila.setOpaque(false);
        fila.setAlignmentX(Component.LEFT_ALIGNMENT);
        fila.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        for (int i = 0; i < componentes.length; i++) {
            if (i > 0) {
                fila.add(Box.createHorizontalStrut(10));
            }
            ((JComponent) componentes[i]).setAlignmentY(Component.CENTER_ALIGNMENT);
            componentes[i].setMaximumSize(componentes[i].getPreferredSize());
            fila.add(componentes[i]);
        }
        fila.add(Box.createHorizontalGlue());
        return fila;
    }

    private static JLabel numero(Color color) {
        return Estilo.conFuente(new JLabel("0"), Estilo.negrita(44f), color);
    }

    private Tarjeta tarjetaResumen(String titulo, JLabel valor, Icon icono) {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(0, 6), 18);
        tarjeta.setBorder(BorderFactory.createEmptyBorder(10, 22, 10, 22));
        JLabel etiqueta = new JLabel("<html><div style='text-align:center'>" + titulo + "</div></html>", SwingConstants.CENTER);
        etiqueta.setFont(Estilo.negrita(19f));
        etiqueta.setForeground(Estilo.TEXTO);
        tarjeta.add(etiqueta, BorderLayout.NORTH);
        JPanel pie = new JPanel(new BorderLayout());
        pie.setOpaque(false);
        pie.add(valor, BorderLayout.WEST);
        pie.add(new JLabel(icono), BorderLayout.EAST);
        tarjeta.add(pie, BorderLayout.CENTER);
        return tarjeta;
    }

    public void setBienvenida(String nombre) {
        bienvenida.setText("Bienvenido, " + nombre);
    }

    public void setFecha(LocalDate dia) {
        fecha.setText(dia.format(com.locker.vista.componentes.SelectorFecha.FORMATO));
    }

    public void mostrarTotales(int totalPendientes, int totalActivas, int totalAtrasadas) {
        pendientes.setText(String.valueOf(totalPendientes));
        activas.setText(String.valueOf(totalActivas));
        atrasadas.setText(String.valueOf(totalAtrasadas));
    }

    public ConsultaReservas leerConsulta() {
        return new ConsultaReservas((TipoReserva) tipo.getSelectedItem(), (CampoReserva) filtro.getSelectedItem(),
                busqueda.getText(), (CampoReserva) orden.getSelectedItem());
    }

    public void mostrarPagina(String titulo, List<String[]> filas, int pagina, int totalDePaginas) {
        tituloTabla.setText(titulo);
        modelo.setRowCount(0);
        filas.forEach(modelo::addRow);
        paginaActual = pagina;
        paginasTotales = totalDePaginas;
        campoPagina.setText(String.valueOf(pagina));
        totalPaginas.setText("/ " + totalDePaginas);
        alInicio.setEnabled(pagina > 1);
        anterior.setEnabled(pagina > 1);
        siguiente.setEnabled(pagina < totalDePaginas);
        alFinal.setEnabled(pagina < totalDePaginas);
    }

    public void setAlIrAPagina(IntConsumer accion) { alIrAPagina = accion; }

    public void setAlBuscar(Runnable accion) {
        buscar.addActionListener(e -> accion.run());
        busqueda.addActionListener(e -> accion.run());
    }

    public void setAlCambiarTipo(Runnable accion) { tipo.addActionListener(e -> accion.run()); }

    private static class RenderizadorEtiquetaEstado extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean sel,
                                                       boolean foco, int fila, int columna) {
            String estado = String.valueOf(valor);
            String texto = Estilo.etiquetaEstado(estado);
            JComponent etiqueta = new JComponent() {
                @Override
                protected void paintComponent(Graphics graficos) {
                    Graphics2D g = (Graphics2D) graficos.create();
                    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g.setFont(Estilo.negrita(11.5f));
                    int ancho = g.getFontMetrics().stringWidth(texto) + 36;
                    int x = (getWidth() - ancho) / 2;
                    g.setColor(Estilo.fondoEstado(estado));
                    g.fillRoundRect(x, 4, ancho, getHeight() - 8, 8, 8);
                    g.setColor(Estilo.textoEstado(estado));
                    g.drawString(texto, x + 18, (getHeight() + g.getFontMetrics().getAscent()) / 2 - 2);
                    g.dispose();
                }
            };
            return etiqueta;
        }
    }
}
