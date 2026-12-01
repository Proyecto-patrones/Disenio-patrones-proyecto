package com.safelocker.vista.componentes;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.Map;

/** Paleta de colores y fuentes de SafeLocker (tomados de las pantallas de diseño). */
public final class Estilo {

    public static final Color AZUL_MENU_ARRIBA = new Color(0x0B2B6B);
    public static final Color AZUL_MENU_ABAJO = new Color(0x0A1F4F);
    public static final Color AZUL_ITEM = new Color(0x2F63D9);
    public static final Color FONDO = new Color(0xF3F5FB);
    public static final Color BORDE = new Color(0xE1E6F1);
    public static final Color BLANCO = Color.WHITE;
    public static final Color AZUL_TITULO = new Color(0x0B2A66);
    public static final Color AZUL_SECCION = new Color(0x1A4DB8);
    public static final Color AZUL_BOTON = new Color(0x0B4BD3);
    public static final Color MORADO = new Color(0x6A3FD6);
    public static final Color TEXTO = new Color(0x1F2937);
    public static final Color TEXTO_SUAVE = new Color(0x6B7280);
    public static final Color ROJO = new Color(0xD92D3A);
    public static final Color ROJO_SUAVE = new Color(0xF76C6C);
    public static final Color GRIS_BOTON = new Color(0x3C4455);

    // Colores de los casilleros (los definió el equipo)
    public static final Color CASILLERO_DISPONIBLE = new Color(0x43A047);
    public static final Color CASILLERO_PENDIENTE = new Color(0xF28A1B);
    public static final Color CASILLERO_OCUPADO = new Color(0x7A7A7A);
    public static final Color CASILLERO_SELECCIONADO = new Color(0x2F5FE0);

    /** Colores {fondo, texto} de la etiqueta de cada estado de reserva (tabla de búsqueda). */
    private static final Map<String, Color[]> COLORES_ESTADO = Map.of(
            "PENDIENTE", new Color[]{new Color(0xFDE7C7), new Color(0xC2620A)},
            "ACTIVA", new Color[]{new Color(0xDDF1DE), new Color(0x2E7D32)},
            "TIEMPO_CUMPLIDO", new Color[]{new Color(0xEADFFB), new Color(0x6A3FD6)},
            "FINALIZADA", new Color[]{new Color(0xDCE7FB), new Color(0x1F4FB5)},
            "CANCELADA", new Color[]{new Color(0xFBDADD), new Color(0xC62828)});

    private static final String FAMILIA = elegirFamilia();

    private Estilo() {
    }

    private static String elegirFamilia() {
        String[] disponibles = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String preferida : new String[]{"Segoe UI", "Inter", "Helvetica Neue", "Arial"}) {
            if (Arrays.asList(disponibles).contains(preferida)) {
                return preferida;
            }
        }
        return Font.SANS_SERIF;
    }

    public static Font fuente(float tamano) {
        return new Font(FAMILIA, Font.PLAIN, 12).deriveFont(tamano);
    }

    public static Font negrita(float tamano) {
        return new Font(FAMILIA, Font.BOLD, 12).deriveFont(tamano);
    }

    public static Color fondoEstado(String estado) {
        return COLORES_ESTADO.get(estado)[0];
    }

    public static Color textoEstado(String estado) {
        return COLORES_ESTADO.get(estado)[1];
    }

    /** "TIEMPO_CUMPLIDO" → "Tiempo cumplido". */
    public static String etiquetaEstado(String estado) {
        String texto = estado.replace('_', ' ').toLowerCase();
        return Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }

    public static <T extends JComponent> T conFuente(T componente, Font fuente, Color color) {
        componente.setFont(fuente);
        componente.setForeground(color);
        return componente;
    }
}
