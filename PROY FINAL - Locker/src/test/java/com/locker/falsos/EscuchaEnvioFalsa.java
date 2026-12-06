package com.locker.falsos;

import com.locker.modelo.notificacion.EscuchaEnvio;

import java.util.ArrayList;
import java.util.List;

// Escucha de pruebas: anota qué resultado le avisaron
public class EscuchaEnvioFalsa implements EscuchaEnvio {

    public final List<String> enviados = new ArrayList<>();
    public final List<String> fallos = new ArrayList<>();

    @Override
    public void enviado(String destinatario) {
        enviados.add(destinatario);
    }

    @Override
    public void fallo(String destinatario, String motivo) {
        fallos.add(motivo);
    }
}
