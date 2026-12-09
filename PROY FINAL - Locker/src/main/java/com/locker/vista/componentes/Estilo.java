package com.locker.vista.componentes;

import javax.swing.JComponent;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.Map;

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

    public static final Color CASILLERO_DISPONIBLE = new Color(0x43A047);
    public static final Color CASILLERO_PENDIENTE = new Color(0xF28A1B);
    public static final Color CASILLERO_OCUPADO = new Color(0x7A7A7A);
    public static final Color CASILLERO_ATRASADO = ROJO;
    public static final Color CASILLERO_SELECCIONADO = new Color(0x2F5FE0);

    private static final Map<String, Color[]> COLORES_ESTADO = Map.of(
            "PENDIENTE", new Color[]{new Color(0xFDE7C7), new Color(0xC2620A)},
            "ACTIVA", new Color[]{new Color(0xDDF1DE), new Color(0x2E7D32)},
            // Color antiguo (Blanco-Morado): "TIEMPO_CUMPLIDO", new Color[]{new Color(0xEADFFB), new Color(0x6A3FD6)},
            "TIEMPO_CUMPLIDO", new Color[]{new Color(0xFBDADD), new Color(0xC62828)},
            "FINALIZADA", new Color[]{new Color(0xDCE7FB), new Color(0x1F4FB5)},
            "CANCELADA", new Color[]{new Color(0xFBDADD), new Color(0xC62828)});

    private static final Font INTER = cargar("Inter-Regular.ttf", Font.PLAIN);
    private static final Font INTER_SEMIBOLD = cargar("Inter-SemiBold.ttf", Font.BOLD);

    private Estilo() {
    }

    private static Font cargar(String archivo, int estiloDeRespaldo) {
        try (InputStream entrada = Estilo.class.getResourceAsStream("/fuentes/" + archivo)) {
            Font fuente = Font.createFont(Font.TRUETYPE_FONT, entrada);
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(fuente);
            return fuente;
        } catch (IOException | FontFormatException | RuntimeException e) {
            return new Font(Font.SANS_SERIF, estiloDeRespaldo, 12);
        }
    }

    public static void aplicarFuenteGlobal() {
        for (Object clave : Collections.list(UIManager.getDefaults().keys())) {
            if (UIManager.get(clave) instanceof FontUIResource fuente) {
                Font base = fuente.isBold() ? INTER_SEMIBOLD : INTER;
                UIManager.put(clave, new FontUIResource(base.deriveFont(Font.PLAIN, fuente.getSize2D())));
            }
        }
    }

    public static Font fuente(float tamano) {
        return INTER.deriveFont(Font.PLAIN, tamano);
    }

    public static Font negrita(float tamano) {
        return INTER_SEMIBOLD.deriveFont(Font.PLAIN, tamano);
    }

    public static Color fondoEstado(String estado) {
        return COLORES_ESTADO.get(estado)[0];
    }

    public static Color textoEstado(String estado) {
        return COLORES_ESTADO.get(estado)[1];
    }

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
