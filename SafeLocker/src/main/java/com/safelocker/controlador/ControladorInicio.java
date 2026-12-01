package com.safelocker.controlador;

import com.safelocker.modelo.persona.Empleado;
import com.safelocker.modelo.reserva.Reserva;
import com.safelocker.servicio.ReservaFacade;
import com.safelocker.vista.Mensajes;
import com.safelocker.vista.PanelInicio;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/** Inicio: totales GENERALES (todas las fechas) y tabla solo con las pendientes del día. */
public class ControladorInicio implements ControladorModulo {

    private final PanelInicio vista;
    private final ReservaFacade facade;
    private final Empleado usuario;

    public ControladorInicio(PanelInicio vista, ReservaFacade facade, Empleado usuario) {
        this.vista = vista;
        this.facade = facade;
        this.usuario = usuario;
    }

    @Override
    public void alMostrar() {
        Mensajes.proteger(vista, () -> {
            vista.setBienvenida(usuario.getNombres());
            vista.setFecha(LocalDate.now());
            vista.mostrarTotales(facade.contarPendientes(), facade.contarActivas(), facade.contarAtrasadas());
            List<String[]> filas = facade.listarPendientesDelDia().stream()
                    .map(ControladorInicio::fila)
                    .collect(Collectors.toList());
            vista.mostrarPendientesDelDia(filas);
        });
    }

    private static String[] fila(Reserva reserva) {
        return new String[]{
                reserva.getInicio().format(FichasReserva.HORA),
                reserva.getAlumno().getCodigoEstudiante(),
                reserva.getCasillero().getCodigo(),
                reserva.getEstado().nombre()};
    }
}
