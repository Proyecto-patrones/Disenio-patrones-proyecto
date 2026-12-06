package com.locker.falsos;

import com.locker.correo.CorreoException;
import com.locker.correo.EnviadorCorreo;

import java.util.ArrayList;
import java.util.List;

// Enviador de pruebas: guarda lo "enviado" en una lista y, si se le pide, falla a propósito
public class EnviadorCorreoFalso implements EnviadorCorreo {

    public record Enviado(String destinatario, String asunto, String cuerpo) {
    }

    public final List<Enviado> enviados = new ArrayList<>();
    private final boolean falla;

    public EnviadorCorreoFalso() {
        this(false);
    }

    public EnviadorCorreoFalso(boolean falla) {
        this.falla = falla;
    }

    @Override
    public void enviar(String destinatario, String asunto, String cuerpo) {
        if (falla) {
            throw new CorreoException("servidor caído");
        }
        enviados.add(new Enviado(destinatario, asunto, cuerpo));
    }
}
