package com.safelocker.vista;

import com.safelocker.vista.componentes.Estilo;
import com.safelocker.vista.componentes.Iconos;
import com.safelocker.vista.componentes.TablaEstilo;
import com.safelocker.vista.componentes.Tarjeta;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.util.List;

/** Módulo Inicio: totales generales de reservas y las reservas pendientes del día. */
public class PanelInicio extends JPanel {

    private final JLabel bienvenida = Estilo.conFuente(new JLabel("Bienvenido"), Estilo.negrita(28f), Estilo.AZUL_TITULO);
    private final JLabel fecha = Estilo.conFuente(new JLabel("", SwingConstants.CENTER), Estilo.negrita(16f), Estilo.TEXTO);
    private final JLabel pendientes = numero(new Color(0xF28A1B));
    private final JLabel activas = numero(new Color(0x2E9E3E));
    private final JLabel atrasadas = numero(new Color(0x6A3FD6));
    private final DefaultTableModel modelo = new DefaultTableModel(new String[]{"Hora", "Estudiante", "Casillero", "Estado"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) { return false; }
    };

    public PanelInicio() {
        super(new BorderLayout(0, 18));
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(26, 32, 26, 32));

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

        JPanel arriba = new JPanel(new BorderLayout(0, 20));
        arriba.setOpaque(false);
        arriba.add(cabecera, BorderLayout.NORTH);
        arriba.add(resumen, BorderLayout.CENTER);
        add(arriba, BorderLayout.NORTH);

        JTable tabla = new JTable(modelo);
        TablaEstilo.aplicar(tabla);
        tabla.setRowHeight(44);
        tabla.setRowSelectionAllowed(false);
        tabla.getColumnModel().getColumn(3).setCellRenderer(new RenderizadorEtiquetaEstado());
        JScrollPane desplazamiento = new JScrollPane(tabla);
        desplazamiento.setBorder(BorderFactory.createLineBorder(new Color(0xD3DAEA)));
        desplazamiento.getViewport().setBackground(Color.WHITE);

        JPanel abajo = new JPanel(new BorderLayout(0, 10));
        abajo.setOpaque(false);
        JLabel titulo = new JLabel("<html><span style='color:#0B2A66'>Reservas </span><b style='color:#0B2A66'>PENDIENTES</b> <span style='color:#0B2A66'>del Día</span></html>");
        titulo.setFont(Estilo.negrita(19f));
        abajo.add(titulo, BorderLayout.NORTH);
        abajo.add(desplazamiento, BorderLayout.CENTER);
        add(abajo, BorderLayout.CENTER);
    }

    private static JLabel numero(Color color) {
        return Estilo.conFuente(new JLabel("0"), Estilo.negrita(44f), color);
    }

    private Tarjeta tarjetaResumen(String titulo, JLabel valor, Icon icono) {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(0, 6), 18);
        tarjeta.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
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
        fecha.setText(dia.format(com.safelocker.vista.componentes.SelectorFecha.FORMATO));
    }

    public void mostrarTotales(int totalPendientes, int totalActivas, int totalAtrasadas) {
        pendientes.setText(String.valueOf(totalPendientes));
        activas.setText(String.valueOf(totalActivas));
        atrasadas.setText(String.valueOf(totalAtrasadas));
    }

    /** Cada fila: hora, código del estudiante, casillero y nombre del estado. */
    public void mostrarPendientesDelDia(List<String[]> filas) {
        modelo.setRowCount(0);
        filas.forEach(modelo::addRow);
    }

    /** Dibuja el estado como una etiqueta redondeada con el color propio de cada estado. */
    private static class RenderizadorEtiquetaEstado extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean sel,
                                                       boolean foco, int fila, int columna) {
            String estado = String.valueOf(valor);
            JComponent etiqueta = new JComponent() {
                @Override
                protected void paintComponent(Graphics graficos) {
                    Graphics2D g = (Graphics2D) graficos.create();
                    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g.setFont(Estilo.negrita(11.5f));
                    int ancho = g.getFontMetrics().stringWidth(estado) + 36;
                    int x = (getWidth() - ancho) / 2;
                    g.setColor(Estilo.fondoEstado(estado));
                    g.fillRoundRect(x, 8, ancho, getHeight() - 16, 8, 8);
                    g.setColor(Estilo.textoEstado(estado));
                    g.drawString(estado, x + 18, (getHeight() + g.getFontMetrics().getAscent()) / 2 - 2);
                    g.dispose();
                }
            };
            return etiqueta;
        }
    }
}
