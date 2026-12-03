package com.locker.modelo.notificacion;

import com.locker.modelo.reserva.Reserva;

// Observer: observador concreto. Es el estudiante que reservó: recibe un correo simulado en su cuenta
public class ObservadorCorreo implements Observador {

    private final String correo;

    public ObservadorCorreo(String correo) {
        this.correo = correo;
    }

    @Override
    public void actualizar(Reserva reserva) {
        System.out.printf("[Correo a %s] Reserva confirmada: casillero %s, inicio %s, estado %s%n",
                correo, reserva.getCasillero().getCodigo(), reserva.getInicio(), reserva.getEstado().nombre());
    }
}
