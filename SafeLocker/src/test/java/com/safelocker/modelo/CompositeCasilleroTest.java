package com.safelocker.modelo;

import com.safelocker.modelo.casillero.Casillero;
import com.safelocker.modelo.casillero.ComponenteCasillero;
import com.safelocker.modelo.casillero.EstadoCasillero;
import com.safelocker.modelo.casillero.Lugar;
import com.safelocker.modelo.casillero.Zona;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Evidencia del patrón Composite: casillero, zona y lugar se tratan igual. */
class CompositeCasilleroTest {

    private Casillero casillero(String codigo, EstadoCasillero.Tipo tipo) {
        return new Casillero(0, 1, codigo, new EstadoCasillero(tipo));
    }

    private Zona zonaConEstados(long id, EstadoCasillero.Tipo... tipos) {
        Zona zona = new Zona(id, 1, "Zona " + id, 5, 19);
        for (int i = 0; i < tipos.length; i++) {
            zona.agregar(casillero("A0" + (i + 1), tipos[i]));
        }
        return zona;
    }

    @Test
    void un_casillero_individual_cuenta_como_uno() {
        ComponenteCasillero hoja = casillero("A01", EstadoCasillero.Tipo.DISPONIBLE);
        assertEquals(1, hoja.contarTotal());
        assertEquals(1, hoja.contarDisponibles());
        assertEquals(0, casillero("A02", EstadoCasillero.Tipo.OCUPADO).contarDisponibles());
    }

    @Test
    void una_zona_cuenta_total_y_disponibles_de_sus_casilleros() {
        Zona zona = zonaConEstados(1, EstadoCasillero.Tipo.DISPONIBLE, EstadoCasillero.Tipo.PENDIENTE,
                EstadoCasillero.Tipo.OCUPADO, EstadoCasillero.Tipo.DISPONIBLE);
        assertEquals(4, zona.contarTotal());
        assertEquals(2, zona.contarDisponibles());
    }

    @Test
    void un_lugar_suma_todas_sus_zonas() {
        Lugar lugar = new Lugar(2, "Lugar 2");
        lugar.agregar(zonaConEstados(2, EstadoCasillero.Tipo.DISPONIBLE, EstadoCasillero.Tipo.OCUPADO));
        lugar.agregar(zonaConEstados(3, EstadoCasillero.Tipo.DISPONIBLE, EstadoCasillero.Tipo.DISPONIBLE,
                EstadoCasillero.Tipo.PENDIENTE));

        assertEquals(5, lugar.contarTotal());
        assertEquals(3, lugar.contarDisponibles());
    }

    @Test
    void un_grupo_vacio_cuenta_cero() {
        assertEquals(0, new Lugar(9, "Vacío").contarTotal());
        assertEquals(0, new Zona(9, 9, "Vacía", 5, 5).contarDisponibles());
    }
}
