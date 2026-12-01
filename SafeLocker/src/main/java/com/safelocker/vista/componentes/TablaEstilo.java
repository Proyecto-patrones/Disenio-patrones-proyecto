package com.safelocker.vista.componentes;

import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;

/** Aspecto común de las tablas (Inicio y Administración). */
public final class TablaEstilo {

    private TablaEstilo() {
    }

    public static void aplicar(JTable tabla) {
        tabla.setRowHeight(36);
        tabla.setFont(Estilo.fuente(12.5f));
        tabla.setForeground(Estilo.TEXTO);
        tabla.setGridColor(new Color(0xE5E9F2));
        tabla.setShowVerticalLines(true);
        tabla.setIntercellSpacing(new Dimension(1, 1));
        tabla.setSelectionBackground(new Color(0xDCE7FB));
        tabla.setSelectionForeground(Estilo.TEXTO);
        tabla.setFillsViewportHeight(true);
        tabla.setBackground(Color.WHITE);

        DefaultTableCellRenderer centrado = new DefaultTableCellRenderer();
        centrado.setHorizontalAlignment(SwingConstants.CENTER);
        tabla.setDefaultRenderer(Object.class, centrado);
        tabla.setDefaultRenderer(String.class, centrado);

        JTableHeader cabecera = tabla.getTableHeader();
        cabecera.setReorderingAllowed(false);
        cabecera.setPreferredSize(new Dimension(0, 36));
        cabecera.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel,
                                                           boolean foco, int fila, int columna) {
                JLabel etiqueta = (JLabel) super.getTableCellRendererComponent(t, valor, false, false, fila, columna);
                etiqueta.setHorizontalAlignment(SwingConstants.CENTER);
                etiqueta.setFont(Estilo.negrita(12.5f));
                etiqueta.setForeground(Estilo.AZUL_TITULO);
                etiqueta.setBackground(new Color(0xE9EEF9));
                etiqueta.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(0xD3DAEA)));
                return etiqueta;
            }
        });
    }
}
