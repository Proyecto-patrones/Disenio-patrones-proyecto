package com.locker.modelo.reserva;

import com.locker.modelo.casillero.EstadoCasillero;

import java.time.LocalDateTime;

// State: interfaz de los estados
public interface EstadoReserva {

    void entregarLlave(Reserva r);

    void devolverLlave(Reserva r, LocalDateTime ahora);

    void cancelar(Reserva r);

    void cumplirTiempo(Reserva r);

    void expirarRecojo(Reserva r);

    void actualizarPorTiempo(Reserva r, LocalDateTime ahora);

    String nombre();

    LocalDateTime finDeOcupacion(Reserva r);

    EstadoCasillero.Tipo tipoCasillero();
}
