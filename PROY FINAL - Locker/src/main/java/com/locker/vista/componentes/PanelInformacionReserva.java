package com.locker.vista.componentes;

import com.locker.vista.FichaReserva;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class PanelInformacionReserva extends Tarjeta {

    // el nombre del alumno se ve mucho más grande que el resto de datos
    private final JLabel alumno = Estilo.conFuente(new JLabel("-"), Estilo.negrita(24f), Estilo.AZUL_TITULO);
    private final JLabel codigo = valor();
    private final JLabel casillero = valor();
    private final JLabel fecha = valor();
    private final JLabel hora = valor();
    private final JLabel duracion = valor();
    private final EtiquetaEstado estado = new EtiquetaEstado();

    public PanelInformacionReserva() {
        super(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 3;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(0, 0, 12, 0);
        add(Estilo.conFuente(new JLabel("Información de la Reserva"), Estilo.negrita(15f), Estilo.AZUL_SECCION), c);

        c.gridwidth = 1;
        c.insets = new Insets(7, 0, 7, 10);
        fila(c, 1, Iconos.usuario(20, Estilo.AZUL_TITULO), "Alumno:", alumno);
        fila(c, 2, Iconos.carnet(20, Estilo.AZUL_TITULO), "Código Alumno:", codigo);
        fila(c, 3, Iconos.casillero(20, Estilo.AZUL_TITULO), "Casillero:", casillero);
        fila(c, 4, Iconos.calendario(20, Estilo.AZUL_TITULO), "Fecha Reserva:", fecha);
        fila(c, 5, Iconos.reloj(20, Estilo.AZUL_TITULO), "Hora Reserva:", hora);
        fila(c, 6, Iconos.calendario(20, Estilo.AZUL_TITULO), "Duración Reserva:", duracion);
        fila(c, 7, Iconos.reloj(20, Estilo.AZUL_TITULO), "Estado Actual:", estado);
        c.gridy = 8;
        c.gridx = 0;
        c.gridwidth = 3;
        c.weighty = 1;
        add(new javax.swing.JPanel() {{ setOpaque(false); }}, c);
        limpiar();
    }

    private void fila(GridBagConstraints c, int y, Icon icono, String titulo, java.awt.Component valor) {
        c.gridy = y;
        c.gridx = 0;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        add(new JLabel(icono), c);
        c.gridx = 1;
        add(Estilo.conFuente(new JLabel(titulo), Estilo.negrita(13.5f), Estilo.TEXTO), c);
        c.gridx = 2;
        c.weightx = 1;
        c.anchor = GridBagConstraints.WEST;
        add(valor, c);
        c.anchor = GridBagConstraints.WEST;
    }

    private static JLabel valor() {
        return Estilo.conFuente(new JLabel("-"), Estilo.fuente(14f), Estilo.TEXTO);
    }

    public void mostrar(FichaReserva ficha) {
        alumno.setText(ficha.alumno());
        codigo.setText(ficha.codigo());
        casillero.setText(ficha.casillero());
        fecha.setText(ficha.fecha());
        hora.setText(ficha.hora());
        duracion.setText(ficha.duracion());
        estado.mostrar(ficha.estado());
    }

    public void limpiar() {
        for (JLabel etiqueta : new JLabel[]{alumno, codigo, casillero, fecha, hora, duracion}) {
            etiqueta.setText("-");
        }
        estado.limpiar();
    }

    private static class EtiquetaEstado extends JLabel {
        private Color fondo;

        EtiquetaEstado() {
            setFont(Estilo.negrita(13f));
            setBorder(BorderFactory.createEmptyBorder(5, 16, 5, 16));
            setOpaque(false);
            limpiar();
        }

        void mostrar(String nombreEstado) {
            fondo = Estilo.fondoEstado(nombreEstado);
            setForeground(Estilo.textoEstado(nombreEstado));
            setText(Estilo.etiquetaEstado(nombreEstado));
            repaint();
        }

        void limpiar() {
            fondo = null;
            setText("-");
            setForeground(Estilo.TEXTO);
            repaint();
        }

        @Override
        public java.awt.Dimension getMaximumSize() {
            return getPreferredSize();
        }

        @Override
        protected void paintComponent(java.awt.Graphics g) {
            if (fondo != null) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(fondo);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }
}
