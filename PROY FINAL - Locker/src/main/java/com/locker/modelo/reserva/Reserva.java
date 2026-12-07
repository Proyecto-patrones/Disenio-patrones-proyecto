package com.locker.modelo.reserva;

import com.locker.modelo.casillero.Casillero;
import com.locker.modelo.persona.Alumno;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

// State: contexto, guarda el estado actual y le delega las operaciones
public class Reserva {

    public static final Duration TIEMPO_RECOJO = Duration.ofMinutes(15);
    public static final Duration TIEMPO_ANTICIPACION_RECOJO = Duration.ofMinutes(15);

    public static final int DURACION_MINIMA_DIAS = 1;
    public static final int DURACION_MAXIMA_DIAS = 4;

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

    public static Reserva nueva(Alumno alumno, Casillero casillero, long empleadoId,
                                LocalDateTime inicio, int dias) {
        return new Reserva(0, alumno, casillero, empleadoId, inicio, dias, new EstadoPendiente());
    }

    public void entregarLlave() { estado.entregarLlave(this); }

    public void devolverLlave(LocalDateTime ahora) { estado.devolverLlave(this, ahora); }

    public void cancelar() { estado.cancelar(this); }

    public void cumplirTiempo() { estado.cumplirTiempo(this); }

    public void expirarRecojo() { estado.expirarRecojo(this); }

    public void actualizarPorTiempo(LocalDateTime ahora) { estado.actualizarPorTiempo(this, ahora); }

    void setEstado(EstadoReserva nuevo) {    // transición (sin modificador: visible solo en el paquete, para que los estados la llamen)
        System.out.println("Reserva " + alumno.getCodigoEstudiante() + ": " + estado.nombre()
                + " -> " + nuevo.nombre());
        this.estado = nuevo;
    }

    public LocalDateTime getInicio() { return inicio; }

    public LocalDateTime getLimiteRecojo() { return inicio.plus(TIEMPO_RECOJO); }

    public LocalDateTime getFin() { return inicio.plusDays(dias); }

    public LocalDateTime getAperturaRecojo() {
        return inicio.minus(TIEMPO_ANTICIPACION_RECOJO);
    }

    public Duration tiempoRestante(LocalDateTime ahora) {
        return Duration.between(ahora, getFin());
    }

    public boolean esDiaDeRecojo(LocalDateTime ahora) {
        return ahora.toLocalDate().equals(inicio.toLocalDate());
    }

    public boolean puedeRecogerLlave(LocalDateTime ahora) {
        return esDiaDeRecojo(ahora) && !ahora.isBefore(getAperturaRecojo());
    }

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
