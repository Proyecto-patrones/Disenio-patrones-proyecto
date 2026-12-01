package com.safelocker.modelo.reserva;

import com.safelocker.modelo.casillero.EstadoCasillero;

import java.time.LocalDateTime;

/**
 * Interfaz Estado del patrón State (como "EstadoPedido" del ejemplo del profesor): declara TODAS las operaciones que puede recibir una
 * reserva. Cada estado concreto decide si las permite (y a qué estado pasa) o las rechaza,
 * así no hay if/switch por estado en el resto del sistema.
 */
public interface EstadoReserva {

    /** El empleado entrega la llave al alumno. */
    void entregarLlave(Reserva r);

    /** El alumno devuelve la llave. */
    void devolverLlave(Reserva r);

    /** Se cancela la reserva antes de que empiece. */
    void cancelar(Reserva r);

    /** Se acabó el plazo de la reserva y la llave sigue sin devolverse. */
    void cumplirTiempo(Reserva r);

    /** Pasaron los 15 minutos de recojo y la llave no se recogió. */
    void expirarRecojo(Reserva r);

    /** Revisa si, por el paso del tiempo, la reserva debe cambiar de estado. */
    void actualizarPorTiempo(Reserva r, LocalDateTime ahora);

    /** Nombre del estado tal como se guarda en la base de datos (PENDIENTE, ACTIVA...). */
    String nombre();

    /** Hasta cuándo ocupa el casillero la reserva en este estado; null si ya no lo ocupa. */
    LocalDateTime finDeOcupacion(Reserva r);

    /** Cómo se ve el casillero mientras la reserva esté en este estado. */
    EstadoCasillero.Tipo tipoCasillero();
}
