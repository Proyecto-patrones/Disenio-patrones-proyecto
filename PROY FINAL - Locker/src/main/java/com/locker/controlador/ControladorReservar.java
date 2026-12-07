package com.locker.controlador;

import com.locker.modelo.casillero.Sede;
import com.locker.modelo.casillero.Zona;
import com.locker.modelo.notificacion.EscuchaEnvio;
import com.locker.modelo.persona.Alumno;
import com.locker.modelo.persona.UsuarioSistema;
import com.locker.excepcion.NegocioException;
import com.locker.servicio.ReservaFacade;
import com.locker.vista.Mensajes;
import com.locker.vista.PanelReservar;
import com.locker.vista.componentes.SelectorFecha;

import javax.swing.SwingUtilities;
import java.time.LocalDateTime;

// tambien escucha el resultado del envio del correo (llega desde el hilo de envio) y lo muestra en pantalla
public class ControladorReservar implements ControladorModulo, EscuchaEnvio {

    private final PanelReservar vista;
    private final ReservaFacade facade;
    private final UsuarioSistema usuario;

    private Alumno alumnoConsultado;
    private LocalDateTime inicioConsultado;
    private int diasConsultados;
    private Zona zonaConsultada;
    private boolean zonasCargadas;

    public ControladorReservar(PanelReservar vista, ReservaFacade facade, UsuarioSistema usuario) {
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
        Sede sede = facade.consultarSedeDeZona(idZona, inicioConsultado, diasConsultados);
        zonaConsultada = sede.buscarZona(idZona).orElseThrow();
        vista.mostrarMapa(sede, zonaConsultada);
    }

    private void actualizarResumen() {
        if (alumnoConsultado == null) {
            return;
        }
        String codigo = vista.getCodigoCasillero();
        vista.mostrarResumen(
                alumnoConsultado.getNombreCompleto(),
                alumnoConsultado.getCodigoEstudiante(),
                inicioConsultado.toLocalDate().format(SelectorFecha.FORMATO),
                inicioConsultado.toLocalTime().format(FichasReserva.HORA),
                FichasReserva.duracion(diasConsultados) + " (hasta el "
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

        Mensajes.proteger(vista, () -> cargarMapa(zonaConsultada.getId()));
        if (creada) {
            vista.habilitarConfirmar(false);
            String correo = alumnoConsultado.getCorreo();
            if (correo != null && !correo.isBlank()) {
                vista.mostrarEnviando(correo);
            }
        }
    }

    // el resultado llega desde el hilo de envio; Swing solo se toca desde su propio hilo
    @Override
    public void enviado(String destinatario) {
        SwingUtilities.invokeLater(() -> vista.mostrarCorreoEnviado(destinatario));
    }

    @Override
    public void fallo(String destinatario, String motivo) {
        SwingUtilities.invokeLater(() -> vista.mostrarCorreoFallido(motivo));
    }
}
