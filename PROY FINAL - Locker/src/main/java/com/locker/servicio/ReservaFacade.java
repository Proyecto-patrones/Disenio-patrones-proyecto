package com.locker.servicio;

import com.locker.dao.AlumnoDAO;
import com.locker.dao.CasilleroDAO;
import com.locker.dao.ReservaDAO;
import com.locker.dao.UbicacionDAO;
import com.locker.correo.EnviadorCorreo;
import com.locker.excepcion.NegocioException;
import com.locker.modelo.casillero.Casillero;
import com.locker.modelo.casillero.EstadoCasillero;
import com.locker.modelo.casillero.Sede;
import com.locker.modelo.casillero.Zona;
import com.locker.modelo.notificacion.EscuchaEnvio;
import com.locker.modelo.notificacion.NotificadorReservas;
import com.locker.modelo.notificacion.Observador;
import com.locker.modelo.notificacion.ObservadorCorreo;
import com.locker.modelo.persona.Alumno;
import com.locker.modelo.persona.EstadoPersona;
import com.locker.modelo.reserva.ConsultaReservas;
import com.locker.modelo.reserva.Reserva;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.Executor;

// Facade: la vista y los controladores solo usan esta clase para las reservas
public class ReservaFacade {

    private static final String PATRON_CODIGO = "^U\\d{8}$";

    private final AlumnoDAO alumnoDAO;
    private final CasilleroDAO casilleroDAO;
    private final ReservaDAO reservaDAO;
    private final UbicacionDAO ubicacionDAO;
    private final NotificadorReservas notificador;
    private final EnviadorCorreo enviador;
    private final Executor hiloDeEnvio;
    private EscuchaEnvio escucha = EscuchaEnvio.NINGUNA;
    private static final DateTimeFormatter HORA_MINUTO = DateTimeFormatter.ofPattern("HH:mm");

    public ReservaFacade(AlumnoDAO alumnoDAO, CasilleroDAO casilleroDAO, ReservaDAO reservaDAO,
                         UbicacionDAO ubicacionDAO, NotificadorReservas notificador,
                         EnviadorCorreo enviador, Executor hiloDeEnvio) {
        this.alumnoDAO = alumnoDAO;
        this.casilleroDAO = casilleroDAO;
        this.reservaDAO = reservaDAO;
        this.ubicacionDAO = ubicacionDAO;
        this.notificador = notificador;
        this.enviador = enviador;
        this.hiloDeEnvio = hiloDeEnvio;
    }

    // la pantalla pide que se le avise cómo terminó el envío del correo
    public void setEscuchaEnvio(EscuchaEnvio escucha) {
        this.escucha = escucha;
    }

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

        String zona = nombreZona(idZona);
        Reserva reserva = Reserva.nueva(alumno, casillero, idEmpleado, inicio, dias);
        reserva.setId(reservaDAO.insertar(reserva));

        // Observer: el estudiante se suscribe, se le avisa (recibe su correo) y se retira
        Observador estudiante = new ObservadorCorreo(alumno.getCorreo(), enviador, hiloDeEnvio, escucha);
        notificador.agregar(estudiante);
        notificador.reservaCreada(reserva, zona);
        notificador.eliminar(estudiante);
        return reserva;
    }

    public synchronized Reserva ocuparCasillero(String codigoEstudiante) {
        Reserva reserva = consultarReservaVigente(codigoEstudiante);
        LocalDateTime ahora = LocalDateTime.now();

        if (!reserva.esDiaDeRecojo(ahora)) {
            throw new NegocioException("La reserva es para el " + reserva.getFecha()
                    + ". La llave se entrega desde ese día.");
        }

        if (!reserva.puedeRecogerLlave(ahora)) {
            throw new NegocioException("Aún no puede recoger la llave. Podrá hacerlo a partir de las "
                    + reserva.getAperturaRecojo().format(HORA_MINUTO) + ".");
        }

        reserva.entregarLlave();
        reservaDAO.actualizarEstado(reserva);
        casilleroDAO.actualizarEstado(reserva.getCasillero().getId(), EstadoCasillero.Tipo.OCUPADO);
        return reserva;
    }

    public synchronized Reserva liberarCasillero(String codigoEstudiante) {
        Reserva reserva = consultarReservaVigente(codigoEstudiante);
        reserva.devolverLlave(LocalDateTime.now());
        reservaDAO.actualizarEstado(reserva);
        casilleroDAO.actualizarEstado(reserva.getCasillero().getId(), EstadoCasillero.Tipo.DISPONIBLE);
        return reserva;
    }

    public synchronized Reserva cancelarReserva(String codigoEstudiante) {
        Reserva reserva = consultarReservaVigente(codigoEstudiante);
        reserva.cancelar();
        reservaDAO.actualizarEstado(reserva);
        return reserva;
    }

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

    public Reserva consultarReservaVigente(String codigoEstudiante) {
        String codigo = normalizarCodigo(codigoEstudiante);
        actualizarVencimientos();
        return reservaDAO.buscarVigentePorAlumno(codigo)
                .orElseThrow(() -> new NegocioException("El alumno " + codigo + " no tiene una reserva vigente."));
    }

    public Sede consultarSedeDeZona(long idZona, LocalDateTime inicio, int dias) {
        actualizarVencimientos();
        Sede sede = ubicacionDAO.listarSedes().stream()
                .filter(l -> l.buscarZona(idZona).isPresent())
                .findFirst()
                .orElseThrow(() -> new NegocioException("La zona seleccionada no existe."));
        LocalDateTime fin = inicio.plusDays(dias);
        List<Reserva> vigentes = reservaDAO.listarVigentes();
        for (Zona zona : sede.getZonas()) {
            for (Casillero casillero : casilleroDAO.listarPorZona(zona.getId())) {
                casillero.getEstado().setTipo(situacionEnFranja(casillero.getId(), vigentes, inicio, fin));
                zona.agregar(casillero);
            }
        }
        return sede;
    }

    public List<Zona> listarZonas() {
        return ubicacionDAO.listarSedes().stream().flatMap(s -> s.getZonas().stream()).toList();
    }

    public String nombreZona(long idZona) {
        return listarZonas().stream().filter(z -> z.getId() == idZona)
                .map(Zona::getNombre).findFirst().orElse("Zona " + idZona);
    }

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

    public List<Reserva> listarReservas(ConsultaReservas consulta) {
        LocalDate hoy = LocalDate.now();
        List<Reserva> delTipo = reservaDAO.listarPorEstado(consulta.tipo().estado()).stream()
                .filter(r -> consulta.tipo().incluye(r, hoy))
                .toList();
        return consulta.aplicarA(delTipo);
    }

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
