package com.safelocker.vista.componentes;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

/** Campo de fecha dd/MM/yyyy con botón de calendario (Swing no trae un selector de fecha estándar). */
public class SelectorFecha extends JPanel {

    public static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final JTextField campo = CampoTexto.texto("dd/mm/aaaa");
    private final JButton boton = new JButton(Iconos.calendario(18, Estilo.TEXTO_SUAVE));
    private LocalDate minima;   // null = sin límite
    private LocalDate maxima;

    public SelectorFecha(LocalDate inicial) {
        super(new BorderLayout(4, 0));
        setOpaque(false);
        campo.setText(inicial.format(FORMATO));
        boton.setBorderPainted(false);
        boton.setContentAreaFilled(false);
        boton.setFocusPainted(false);
        boton.addActionListener(e -> abrirCalendario());
        add(campo, BorderLayout.CENTER);
        add(boton, BorderLayout.EAST);
    }

    /** Fecha escrita o null si el texto no es una fecha válida. */
    public LocalDate getFecha() {
        try {
            return LocalDate.parse(campo.getText().trim(), FORMATO);
        } catch (java.time.format.DateTimeParseException e) {
            return null;
        }
    }

    /** Limita las fechas que se pueden elegir en el calendario (ambas inclusive). */
    public void setRango(LocalDate minima, LocalDate maxima) {
        this.minima = minima;
        this.maxima = maxima;
    }

    public void setFecha(LocalDate fecha) {
        campo.setText(fecha.format(FORMATO));
    }

    private void abrirCalendario() {
        LocalDate actual = getFecha() == null ? LocalDate.now() : getFecha();
        JDialog dialogo = new JDialog(SwingUtilities.getWindowAncestor(this), "Elegir fecha", java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        dialogo.setLayout(new BorderLayout());
        PanelMes panel = new PanelMes(YearMonth.from(actual), actual, minima, maxima, fecha -> {
            setFecha(fecha);
            dialogo.dispose();
        });
        dialogo.add(panel);
        dialogo.pack();
        dialogo.setResizable(false);
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    /** Calendario mensual sencillo con navegación por mes. */
    private static class PanelMes extends JPanel {

        private final JLabel titulo = new JLabel("", SwingConstants.CENTER);
        private final JPanel dias = new JPanel(new GridLayout(0, 7, 3, 3));
        private final LocalDate seleccionada;
        private final java.util.function.Consumer<LocalDate> alElegir;
        private final LocalDate minima;
        private final LocalDate maxima;
        private YearMonth mes;

        PanelMes(YearMonth mes, LocalDate seleccionada, LocalDate minima, LocalDate maxima,
                 java.util.function.Consumer<LocalDate> alElegir) {
            super(new BorderLayout(0, 6));
            this.mes = mes;
            this.seleccionada = seleccionada;
            this.minima = minima;
            this.maxima = maxima;
            this.alElegir = alElegir;
            setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            setBackground(Color.WHITE);
            dias.setOpaque(false);

            JButton anterior = new JButton("<");
            JButton siguiente = new JButton(">");
            anterior.addActionListener(e -> cambiarMes(-1));
            siguiente.addActionListener(e -> cambiarMes(1));
            titulo.setFont(Estilo.negrita(14f));
            JPanel cabecera = new JPanel(new BorderLayout());
            cabecera.setOpaque(false);
            cabecera.add(anterior, BorderLayout.WEST);
            cabecera.add(titulo, BorderLayout.CENTER);
            cabecera.add(siguiente, BorderLayout.EAST);
            add(cabecera, BorderLayout.NORTH);
            add(dias, BorderLayout.CENTER);
            pintar();
        }

        private void cambiarMes(int delta) {
            mes = mes.plusMonths(delta);
            pintar();
        }

        private void pintar() {
            titulo.setText(Character.toUpperCase(mes.getMonth().getDisplayName(TextStyle.FULL, new Locale("es")).charAt(0))
                    + mes.getMonth().getDisplayName(TextStyle.FULL, new Locale("es")).substring(1) + " " + mes.getYear());
            dias.removeAll();
            for (String d : new String[]{"L", "M", "M", "J", "V", "S", "D"}) {
                JLabel etiqueta = new JLabel(d, SwingConstants.CENTER);
                etiqueta.setFont(Estilo.negrita(12f));
                etiqueta.setForeground(Estilo.TEXTO_SUAVE);
                dias.add(etiqueta);
            }
            int desfase = mes.atDay(1).getDayOfWeek().getValue() - 1;
            for (int i = 0; i < desfase; i++) {
                dias.add(new JLabel());
            }
            for (int dia = 1; dia <= mes.lengthOfMonth(); dia++) {
                LocalDate fecha = mes.atDay(dia);
                JButton boton = new JButton(String.valueOf(dia));
                boton.setPreferredSize(new Dimension(36, 28));
                boton.setMargin(new java.awt.Insets(0, 0, 0, 0));
                boton.setFocusPainted(false);
                if (fecha.equals(seleccionada)) {
                    boton.setBackground(Estilo.AZUL_BOTON);
                    boton.setForeground(Color.WHITE);
                    boton.setOpaque(true);
                }
                boolean permitida = (minima == null || !fecha.isBefore(minima)) && (maxima == null || !fecha.isAfter(maxima));
                boton.setEnabled(permitida);
                boton.addActionListener(e -> alElegir.accept(fecha));
                dias.add(boton);
            }
            revalidate();
            repaint();
            java.awt.Window ventana = SwingUtilities.getWindowAncestor(this);
            if (ventana != null) {
                ventana.pack();
            }
        }
    }
}
