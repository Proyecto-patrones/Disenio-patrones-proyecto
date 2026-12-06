package com.locker.modelo;

import com.locker.modelo.casillero.Casillero;
import com.locker.modelo.casillero.ComponenteCasillero;
import com.locker.modelo.casillero.EstadoCasillero;
import com.locker.modelo.casillero.Sede;
import com.locker.modelo.casillero.Zona;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// pruebas del Composite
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
    void una_sede_suma_todas_sus_zonas() {
        Sede sede = new Sede(2, "Sede Principal");
        sede.agregar(zonaConEstados(2, EstadoCasillero.Tipo.DISPONIBLE, EstadoCasillero.Tipo.OCUPADO));
        sede.agregar(zonaConEstados(3, EstadoCasillero.Tipo.DISPONIBLE, EstadoCasillero.Tipo.DISPONIBLE,
                EstadoCasillero.Tipo.PENDIENTE));

        assertEquals(5, sede.contarTotal());
        assertEquals(3, sede.contarDisponibles());
    }

    @Test
    void la_jerarquia_es_sede_zonas_101_102_103_y_casilleros() {
        Sede sede = new Sede(1, "Sede Principal");
        for (int numero = 101; numero <= 103; numero++) {
            Zona zona = new Zona(numero, 1, "Zona " + numero, 5, 19);
            zona.agregar(casillero("A01", EstadoCasillero.Tipo.DISPONIBLE));
            zona.agregar(casillero("A02", EstadoCasillero.Tipo.OCUPADO));
            sede.agregar(zona);
        }

        assertEquals(List.of("Zona 101", "Zona 102", "Zona 103"),
                sede.getZonas().stream().map(Zona::getNombre).toList());
        assertEquals(List.of("A01", "A02"),
                sede.getZonas().get(0).getCasilleros().stream().map(Casillero::getNombre).toList());
        assertEquals(6, sede.contarTotal());
        assertEquals(3, sede.contarDisponibles());
        assertTrue(sede.buscarZona(102).isPresent());
        assertTrue(sede.buscarZona(999).isEmpty());
    }

    @Test
    void se_puede_quitar_un_hijo_y_los_totales_se_recalculan() {
        Zona zona = zonaConEstados(1, EstadoCasillero.Tipo.DISPONIBLE, EstadoCasillero.Tipo.DISPONIBLE);
        Sede sede = new Sede(1, "Sede Principal");
        sede.agregar(zona);
        assertEquals(2, sede.contarTotal());

        zona.eliminar(zona.getCasilleros().get(0));
        assertEquals(1, sede.contarTotal());
        sede.eliminar(zona);
        assertEquals(0, sede.contarTotal());
    }

    @Test
    void un_grupo_vacio_cuenta_cero() {
        assertEquals(0, new Sede(9, "Vacío").contarTotal());
        assertEquals(0, new Zona(9, 9, "Vacía", 5, 5).contarDisponibles());
    }

    @Test
    void mostrar_imprime_el_arbol_con_sangria_como_el_ejemplo_de_carpetas() {
        Sede sede = new Sede(1, "Lima-Este");
        Zona zona = new Zona(1, 1, "Zona 101", 1, 2);
        zona.agregar(new Casillero(1, 1, "A01", new EstadoCasillero(EstadoCasillero.Tipo.DISPONIBLE)));
        zona.agregar(new Casillero(2, 1, "A02", new EstadoCasillero(EstadoCasillero.Tipo.OCUPADO)));
        sede.agregar(zona);

        java.io.ByteArrayOutputStream salida = new java.io.ByteArrayOutputStream();
        java.io.PrintStream original = System.out;
        System.setOut(new java.io.PrintStream(salida, true));
        try {
            sede.mostrar("");
        } finally {
            System.setOut(original);
        }
        String texto = salida.toString();
        org.junit.jupiter.api.Assertions.assertTrue(texto.contains("[SEDE] Lima-Este (1 de 2 disponibles)"), texto);
        org.junit.jupiter.api.Assertions.assertTrue(texto.contains(" [ZONA] Zona 101"), texto);
        org.junit.jupiter.api.Assertions.assertTrue(texto.contains("  [CAS] A02 (OCUPADO)"), texto);
    }
}
