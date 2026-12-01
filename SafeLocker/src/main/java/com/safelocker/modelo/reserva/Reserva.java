package com.safelocker.modelo.reserva;

import com.safelocker.modelo.casillero.Casillero;
import com.safelocker.modelo.persona.Alumno;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * CONTEXTO del patrón State: guarda el estado actual y le delega cada operación.
 * Su comportamiento cambia según el estado sin ningún if/switch por estado.
 */
public class Reserva {

    /** Tiempo que tiene el alumno para recoger la llave desde la hora reservada. */
    public static final Duration TIEMPO_RECOJO = Duration.ofMinutes(15);

    /** La reserva puede durar de 1 a 4 días (plazo para devolver la llave). */
    public static final int DURACION_MINIMA_DIAS = 1;
    public static final int DURACION_MAXIMA_DIAS = 4;

    /** Solo se puede reservar para hoy y hasta 2 días después de hoy. */
    public static final int ANTICIPACION_MAXIMA_DIAS = 2;

    private long id;
    private final Alumno alumno;
    private final Casillero casillero;
    private final long empleadoId;
    private final LocalDateTime inicio;
    private final int dias;
    private EstadoReserva estado;

    public Reserva(long id, Alumno alumno, Casillero casillero, long empleadoId,
                   LocalDateTime inicio, int dias, EstadoReserva estado) {
        this.id = id;
        this.alumno = alumno;
        this.casillero = casillero;
        this.empleadoId = empleadoId;
        this.inicio = inicio;
        this.dias = dias;
        this.estado = estado;
    }

    /** Toda reserva nueva empieza en estado PENDIENTE. */
    public static Reserva nueva(Alumno alumno, Casillero casillero, long empleadoId,
                                LocalDateTime inicio, int dias) {
        return new Reserva(0, alumno, casillero, empleadoId, inicio, dias, new EstadoPendiente());
    }

    // ---- Operaciones delegadas al estado actual (State) ----

    public void entregarLlave() { estado.entregarLlave(this); }

    public void devolverLlave() { estado.devolverLlave(this); }

    public void cancelar() { estado.cancelar(this); }

    public void cumplirTiempo() { estado.cumplirTiempo(this); }

    public void expirarRecojo() { estado.expirarRecojo(this); }

    public void actualizarPorTiempo(LocalDateTime ahora) { estado.actualizarPorTiempo(this, ahora); }

    /** Transición: la llaman los estados concretos para cambiar el estado del contexto. */
    public void setEstado(EstadoReserva nuevo) {
        this.estado = nuevo;
    }

    // ---- Consultas sobre el tiempo ----

    public LocalDateTime getInicio() { return inicio; }

    public LocalDateTime getLimiteRecojo() { return inicio.plus(TIEMPO_RECOJO); }

    public LocalDateTime getFin() { return inicio.plusDays(dias); }

    /** Tiempo que falta para que termine la reserva (negativo si ya se pasó). */
    public Duration tiempoRestante(LocalDateTime ahora) {
        return Duration.between(ahora, getFin());
    }

    /** La llave se entrega desde el día de la reserva (no antes). */
    public boolean esDiaDeEntrega(LocalDateTime ahora) {
        return !ahora.toLocalDate().isBefore(inicio.toLocalDate());
    }

    /** ¿Esta reserva ocupa el casillero en algún momento de la franja [desde, hasta)? */
    public boolean ocupaDurante(LocalDateTime desde, LocalDateTime hasta) {
        LocalDateTime finOcupacion = estado.finDeOcupacion(this);
        return finOcupacion != null && inicio.isBefore(hasta) && finOcupacion.isAfter(desde);
    }

    public int getDias() { return dias; }

    public LocalDate getFecha() { return inicio.toLocalDate(); }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public Alumno getAlumno() { return alumno; }
    public Casillero getCasillero() { return casillero; }
    public long getEmpleadoId() { return empleadoId; }
    public EstadoReserva getEstado() { return estado; }
}
