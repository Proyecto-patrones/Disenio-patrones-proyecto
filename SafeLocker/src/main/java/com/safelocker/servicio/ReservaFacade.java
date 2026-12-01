package com.safelocker.servicio;

import com.safelocker.dao.AlumnoDAO;
import com.safelocker.dao.CasilleroDAO;
import com.safelocker.dao.ReservaDAO;
import com.safelocker.dao.UbicacionDAO;
import com.safelocker.excepcion.NegocioException;
import com.safelocker.modelo.casillero.Casillero;
import com.safelocker.modelo.casillero.EstadoCasillero;
import com.safelocker.modelo.casillero.Lugar;
import com.safelocker.modelo.casillero.Zona;
import com.safelocker.modelo.notificacion.NotificadorReservas;
import com.safelocker.modelo.persona.Alumno;
import com.safelocker.modelo.persona.EstadoPersona;
import com.safelocker.modelo.reserva.Reserva;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

/**
 * FACHADA del patrón Facade: único punto de entrada de la vista para el ciclo de reserva.
 * Esconde la coordinación entre alumnos, casilleros, reservas, estados y notificaciones.
 */
public class ReservaFacade {

    private static final String PATRON_CODIGO = "^U\\d{8}$";

    private final AlumnoDAO alumnoDAO;
    private final CasilleroDAO casilleroDAO;
    private final ReservaDAO reservaDAO;
    private final UbicacionDAO ubicacionDAO;
    private final NotificadorReservas notificador;

    public ReservaFacade(AlumnoDAO alumnoDAO, CasilleroDAO casilleroDAO, ReservaDAO reservaDAO,
                         UbicacionDAO ubicacionDAO, NotificadorReservas notificador) {
        this.alumnoDAO = alumnoDAO;
        this.casilleroDAO = casilleroDAO;
        this.reservaDAO = reservaDAO;
        this.ubicacionDAO = ubicacionDAO;
        this.notificador = notificador;
    }

    // ------------------------------------------------------------------ ciclo de la reserva

    /**
     * Crea una reserva PENDIENTE a nombre del alumno, hecha por el empleado indicado.
     * Reglas: empieza hoy o hasta 2 días después, dura 1 a 4 días, una sola reserva vigente
     * por alumno y casillero libre en toda la franja.
     */
    public synchronized Reserva reservarCasillero(String codigoEstudiante, String codigoCasillero,
                                                  long idZona, LocalDateTime inicio, int dias, long idEmpleado) {
        validarInicio(inicio);
        validarDias(dias);
        Alumno alumno = buscarAlumno(codigoEstudiante);
        if (alumno.getEstado() != EstadoPersona.ACTIVO) {
            throw new NegocioException("El alumno " + alumno.getCodigoEstudiante() + " no está habilitado.");
        }
        reservaDAO.buscarVigentePorAlumno(alumno.getCodigoEstudiante()).ifPresent(vigente -> {
            throw new NegocioException("El alumno ya tiene una reserva vigente (casillero "
                    + vigente.getCasillero().getCodigo() + "). Solo se permite una reserva por alumno.");
        });
        Casillero casillero = casilleroDAO.buscarPorCodigo(idZona, codigoCasillero)
                .orElseThrow(() -> new NegocioException("El casillero " + codigoCasillero + " no existe en esa zona."));
        EstadoCasillero.Tipo situacion = situacionEnFranja(casillero.getId(), reservaDAO.listarVigentes(),
                inicio, inicio.plusDays(dias));
        if (situacion != EstadoCasillero.Tipo.DISPONIBLE) {
            throw new NegocioException("El casillero " + codigoCasillero + " no está disponible en esa fecha y hora.");
        }

        Reserva reserva = Reserva.nueva(alumno, casillero, idEmpleado, inicio, dias);
        reserva.setId(reservaDAO.insertar(reserva));
        notificador.reservaCreada(reserva);          // Observer: avisa sin conocer a los interesados
        return reserva;
    }

    /** Entrega la llave al alumno: PENDIENTE → ACTIVA y el casillero pasa a OCUPADO. */
    public synchronized Reserva ocuparCasillero(String codigoEstudiante) {
        Reserva reserva = consultarReservaVigente(codigoEstudiante);
        if (!reserva.esDiaDeEntrega(LocalDateTime.now())) {
            throw new NegocioException("La reserva es para el " + reserva.getFecha()
                    + ". La llave se entrega desde ese día.");
        }
        reserva.entregarLlave();
        reservaDAO.actualizarEstado(reserva);
        casilleroDAO.actualizarEstado(reserva.getCasillero().getId(), EstadoCasillero.Tipo.OCUPADO);
        return reserva;
    }

    /** Recibe la llave del alumno: ACTIVA o TIEMPO_CUMPLIDO → FINALIZADA y el casillero queda libre. */
    public synchronized Reserva liberarCasillero(String codigoEstudiante) {
        Reserva reserva = consultarReservaVigente(codigoEstudiante);
        reserva.devolverLlave();
        reservaDAO.actualizarEstado(reserva);
        casilleroDAO.actualizarEstado(reserva.getCasillero().getId(), EstadoCasillero.Tipo.DISPONIBLE);
        return reserva;
    }

    /** Cancela una reserva PENDIENTE antes de que empiece. */
    public synchronized Reserva cancelarReserva(String codigoEstudiante) {
        Reserva reserva = consultarReservaVigente(codigoEstudiante);
        reserva.cancelar();
        reservaDAO.actualizarEstado(reserva);
        return reserva;
    }

    /**
     * Aplica el paso del tiempo: PENDIENTE sin llave tras 15 min → CANCELADA (no recogida);
     * ACTIVA que cumple su plazo → TIEMPO_CUMPLIDO. Lo decide cada estado, no la fachada.
     */
    public synchronized void actualizarVencimientos() {
        LocalDateTime ahora = LocalDateTime.now();
        for (Reserva reserva : reservaDAO.listarVigentes()) {
            String antes = reserva.getEstado().nombre();
            reserva.actualizarPorTiempo(ahora);
            if (!antes.equals(reserva.getEstado().nombre())) {
                reservaDAO.actualizarEstado(reserva);
            }
        }
    }

    // ------------------------------------------------------------------ consultas para la vista

    /** La reserva no puede empezar en el pasado ni más de 2 días después de hoy. */
    public void validarInicio(LocalDateTime inicio) {
        if (inicio.isBefore(LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES))) {
            throw new NegocioException("La fecha y hora elegidas ya pasaron.");
        }
        LocalDate ultimoDia = LocalDate.now().plusDays(Reserva.ANTICIPACION_MAXIMA_DIAS);
        if (inicio.toLocalDate().isAfter(ultimoDia)) {
            throw new NegocioException("Solo se puede reservar hasta " + Reserva.ANTICIPACION_MAXIMA_DIAS
                    + " días después de hoy (hasta el " + ultimoDia.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")) + ").");
        }
    }

    /** La reserva dura 1, 2, 3 o 4 días. */
    public void validarDias(int dias) {
        if (dias < Reserva.DURACION_MINIMA_DIAS || dias > Reserva.DURACION_MAXIMA_DIAS) {
            throw new NegocioException("La reserva debe durar entre " + Reserva.DURACION_MINIMA_DIAS
                    + " y " + Reserva.DURACION_MAXIMA_DIAS + " días.");
        }
    }

    public Alumno buscarAlumno(String codigoEstudiante) {
        String codigo = normalizarCodigo(codigoEstudiante);
        return alumnoDAO.buscarPorCodigo(codigo)
                .orElseThrow(() -> new NegocioException("No existe un alumno con el código " + codigo + "."));
    }

    /** Reserva vigente del alumno (ya con los vencimientos al día). */
    public Reserva consultarReservaVigente(String codigoEstudiante) {
        String codigo = normalizarCodigo(codigoEstudiante);
        actualizarVencimientos();
        return reservaDAO.buscarVigentePorAlumno(codigo)
                .orElseThrow(() -> new NegocioException("El alumno " + codigo + " no tiene una reserva vigente."));
    }

    /**
     * Devuelve el Lugar (Composite) al que pertenece la zona, con todos sus casilleros y el
     * estado de cada uno en la franja que empieza en {@code inicio} y dura {@code dias} días.
     */
    public Lugar consultarLugarDeZona(long idZona, LocalDateTime inicio, int dias) {
        Lugar lugar = ubicacionDAO.listarLugares().stream()
                .filter(l -> l.buscarZona(idZona).isPresent())
                .findFirst()
                .orElseThrow(() -> new NegocioException("La zona seleccionada no existe."));
        LocalDateTime fin = inicio.plusDays(dias);
        List<Reserva> vigentes = reservaDAO.listarVigentes();
        for (Zona zona : lugar.getZonas()) {
            for (Casillero casillero : casilleroDAO.listarPorZona(zona.getId())) {
                casillero.getEstado().setTipo(situacionEnFranja(casillero.getId(), vigentes, inicio, fin));
                zona.agregar(casillero);
            }
        }
        return lugar;
    }

    /** Todas las zonas (para el filtro de la pantalla Reservar). */
    public List<Zona> listarZonas() {
        return ubicacionDAO.listarLugares().stream().flatMap(l -> l.getZonas().stream()).toList();
    }

    public String nombreZona(long idZona) {
        return listarZonas().stream().filter(z -> z.getId() == idZona)
                .map(Zona::getNombre).findFirst().orElse("Zona " + idZona);
    }

    // Conteos generales del módulo Inicio (todas las fechas)
    public int contarPendientes() {
        actualizarVencimientos();
        return reservaDAO.contarPorEstado("PENDIENTE");
    }

    public int contarActivas() {
        return reservaDAO.contarPorEstado("ACTIVA");
    }

    public int contarAtrasadas() {
        return reservaDAO.contarPorEstado("TIEMPO_CUMPLIDO");
    }

    /** Reservas PENDIENTES de hoy, ordenadas por hora. */
    public List<Reserva> listarPendientesDelDia() {
        return reservaDAO.listarPendientesDelDia(LocalDate.now());
    }

    // ------------------------------------------------------------------ privados

    /** Lo peor que le pasa al casillero en la franja: OCUPADO > PENDIENTE > DISPONIBLE. */
    private EstadoCasillero.Tipo situacionEnFranja(long idCasillero, List<Reserva> vigentes,
                                                   LocalDateTime desde, LocalDateTime hasta) {
        return vigentes.stream()
                .filter(r -> r.getCasillero().getId() == idCasillero && r.ocupaDurante(desde, hasta))
                .map(r -> r.getEstado().tipoCasillero())
                .max(Comparator.naturalOrder())
                .orElse(EstadoCasillero.Tipo.DISPONIBLE);
    }

    private String normalizarCodigo(String codigoEstudiante) {
        String codigo = codigoEstudiante == null ? "" : codigoEstudiante.trim().toUpperCase();
        if (!codigo.matches(PATRON_CODIGO)) {
            throw new NegocioException("El código del estudiante debe ser la letra U seguida de 8 dígitos (ej. U24310545).");
        }
        return codigo;
    }
}
