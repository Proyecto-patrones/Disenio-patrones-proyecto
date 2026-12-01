package com.safelocker.controlador;

import com.safelocker.modelo.casillero.Lugar;
import com.safelocker.modelo.casillero.Zona;
import com.safelocker.modelo.notificacion.Observador;
import com.safelocker.modelo.persona.Alumno;
import com.safelocker.modelo.persona.Empleado;
import com.safelocker.modelo.reserva.Reserva;
import com.safelocker.excepcion.NegocioException;
import com.safelocker.servicio.ReservaFacade;
import com.safelocker.vista.Mensajes;
import com.safelocker.vista.PanelReservar;
import com.safelocker.vista.componentes.SelectorFecha;

import java.time.LocalDateTime;

/**
 * Reservar: filtra la disponibilidad, deja elegir un casillero y confirma por la fachada.
 * También es OBSERVADOR (Observer): la fachada le avisa cuando la reserva se creó con éxito
 * y él muestra la confirmación en pantalla.
 */
public class ControladorReservar implements ControladorModulo, Observador {

    private final PanelReservar vista;
    private final ReservaFacade facade;
    private final Empleado usuario;

    // Datos de la última consulta: la reserva se confirma con ellos, no con lo que el
    // usuario haya vuelto a escribir en los filtros después de consultar.
    private Alumno alumnoConsultado;
    private LocalDateTime inicioConsultado;
    private int diasConsultados;
    private Zona zonaConsultada;
    private boolean zonasCargadas;

    public ControladorReservar(PanelReservar vista, ReservaFacade facade, Empleado usuario) {
        this.vista = vista;
        this.facade = facade;
        this.usuario = usuario;
        vista.setAlFiltrar(this::filtrar);
        vista.setAlConfirmar(this::confirmar);
        vista.setAlElegirCasillero(this::actualizarResumen);
    }

    @Override
    public void alMostrar() {
        if (!zonasCargadas) {
            zonasCargadas = Mensajes.proteger(vista, () -> vista.setZonas(facade.listarZonas()));
        }
    }

    private void filtrar() {
        Mensajes.proteger(vista, () -> {
            if (vista.getFecha() == null) {
                throw new NegocioException("La fecha no es válida. Usa el formato dd/mm/aaaa.");
            }
            if (vista.getZona() == null) {
                throw new NegocioException("Selecciona una zona.");
            }
            LocalDateTime inicio = LocalDateTime.of(vista.getFecha(), vista.getHora());
            facade.validarInicio(inicio);
            facade.validarDias(vista.getDias());
            Alumno alumno = facade.buscarAlumno(vista.getCodigoEstudiante());
            alumnoConsultado = alumno;
            inicioConsultado = inicio;
            diasConsultados = vista.getDias();
            vista.ocultarExito();
            cargarMapa(vista.getZona().getId());
        });
    }

    private void cargarMapa(long idZona) {
        Lugar lugar = facade.consultarLugarDeZona(idZona, inicioConsultado, diasConsultados);
        zonaConsultada = lugar.buscarZona(idZona).orElseThrow();
        vista.mostrarMapa(lugar, zonaConsultada);   // dispara actualizarResumen()
    }

    private void actualizarResumen() {
        if (alumnoConsultado == null) {
            return;
        }
        String codigo = vista.getCodigoCasillero();
        vista.mostrarResumen(
                alumnoConsultado.getNombreCompleto() + " (" + alumnoConsultado.getCodigoEstudiante() + ")",
                inicioConsultado.toLocalDate().format(SelectorFecha.FORMATO),
                inicioConsultado.toLocalTime().format(FichasReserva.HORA),
                diasConsultados + (diasConsultados == 1 ? " día" : " días") + " (hasta el "
                        + inicioConsultado.plusDays(diasConsultados).format(java.time.format.DateTimeFormatter.ofPattern("dd/MM HH:mm")) + ")",
                codigo == null ? "-" : codigo + " (" + zonaConsultada.getNombre() + ")");
        vista.habilitarConfirmar(codigo != null);
    }

    private void confirmar() {
        String codigoCasillero = vista.getCodigoCasillero();
        if (codigoCasillero == null) {
            Mensajes.advertir(vista, "Selecciona un casillero disponible.");
            return;
        }
        boolean creada = Mensajes.proteger(vista, () -> facade.reservarCasillero(
                alumnoConsultado.getCodigoEstudiante(), codigoCasillero, zonaConsultada.getId(),
                inicioConsultado, diasConsultados, usuario.getId()));
        // Haya salido bien o mal, se vuelve a dibujar el mapa con la disponibilidad real
        Mensajes.proteger(vista, () -> cargarMapa(zonaConsultada.getId()));
        if (creada) {
            vista.habilitarConfirmar(false);
        }
    }

    /** Observer: la reserva se creó con éxito. */
    @Override
    public void actualizar(Reserva reserva) {
        vista.mostrarExito(reserva.getAlumno().getCorreo());
    }
}
