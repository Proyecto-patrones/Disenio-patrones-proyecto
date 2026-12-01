package com.safelocker.modelo.notificacion;

import com.safelocker.modelo.reserva.Reserva;

import java.util.logging.Logger;

/** Observador concreto (como "ClienteEmail"): deja constancia de cada reserva exitosa en la bitácora del sistema. */
public class ObservadorBitacora implements Observador {

    private static final Logger LOG = Logger.getLogger(ObservadorBitacora.class.getName());

    @Override
    public void actualizar(Reserva reserva) {
        LOG.info("Reserva creada: alumno " + reserva.getAlumno().getCodigoEstudiante()
                + ", casillero " + reserva.getCasillero().getCodigo()
                + ", inicio " + reserva.getInicio() + ", estado " + reserva.getEstado().nombre());
    }
}
