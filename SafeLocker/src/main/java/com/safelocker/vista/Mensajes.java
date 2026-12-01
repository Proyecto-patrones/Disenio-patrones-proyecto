package com.safelocker.vista;

import com.safelocker.excepcion.AccesoDatosException;
import com.safelocker.excepcion.NegocioException;

import javax.swing.JOptionPane;
import java.awt.Component;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Todos los avisos al usuario salen por aquí, en español y sin trazas de excepción. */
public final class Mensajes {

    private static final Logger LOG = Logger.getLogger(Mensajes.class.getName());

    private Mensajes() {
    }

    public static void informar(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "SafeLocker", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void error(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "SafeLocker", JOptionPane.ERROR_MESSAGE);
    }

    public static void advertir(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "SafeLocker", JOptionPane.WARNING_MESSAGE);
    }

    public static boolean confirmar(Component padre, String pregunta) {
        Object[] opciones = {"Sí", "No"};
        return JOptionPane.showOptionDialog(padre, pregunta, "Confirmar", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[1]) == 0;
    }

    /**
     * Ejecuta una acción de la pantalla y convierte cualquier error en un mensaje claro.
     * @return true si terminó sin errores.
     */
    public static boolean proteger(Component padre, Runnable accion) {
        try {
            accion.run();
            return true;
        } catch (NegocioException e) {
            advertir(padre, e.getMessage());
        } catch (AccesoDatosException e) {
            LOG.log(Level.SEVERE, e.getMessage(), e);
            error(padre, e.getMessage());
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Error inesperado", e);
            error(padre, "Ocurrió un error inesperado. Intenta nuevamente.");
        }
        return false;
    }
}
