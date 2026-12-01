package com.safelocker.modelo;

import com.safelocker.modelo.casillero.Casillero;
import com.safelocker.modelo.casillero.EstadoCasillero;
import com.safelocker.modelo.casillero.Zona;
import com.safelocker.servicio.InicializadorCasilleros;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Evidencia del patrón Prototype: los casilleros salen de clonar un modelo. */
class PrototypeCasilleroTest {

    private final InicializadorCasilleros inicializador = new InicializadorCasilleros(null, null);

    @Test
    void el_clon_tiene_mismo_tipo_y_zona_pero_estado_distinto() {
        Casillero prototipo = Casillero.modelo(7);
        Casillero clon = prototipo.clone();

        assertNotSame(prototipo, clon);
        assertEquals(prototipo.getTipo(), clon.getTipo());
        assertEquals(prototipo.getZonaId(), clon.getZonaId());
        assertNotSame(prototipo.getEstado(), clon.getEstado());
    }

    @Test
    void cambiar_el_estado_de_un_clon_no_afecta_al_prototipo() {
        Casillero prototipo = Casillero.modelo(1);
        Casillero clon = prototipo.clone();
        clon.getEstado().setTipo(EstadoCasillero.Tipo.OCUPADO);

        assertEquals(EstadoCasillero.Tipo.DISPONIBLE, prototipo.getEstado().getTipo());
        assertEquals(EstadoCasillero.Tipo.OCUPADO, clon.getEstado().getTipo());
    }

    @Test
    void los_clones_de_la_zona_1_suman_115() {
        List<Casillero> casilleros = inicializador.generarCasilleros(new Zona(1, 1, "Zona 1", 5, 23));
        assertEquals(115, casilleros.size());
    }

    @Test
    void las_tres_zonas_suman_los_295_casilleros_de_la_universidad() {
        int total = inicializador.generarCasilleros(new Zona(1, 1, "Zona 1", 5, 23)).size()
                + inicializador.generarCasilleros(new Zona(2, 2, "Zona 2", 5, 19)).size()
                + inicializador.generarCasilleros(new Zona(3, 2, "Zona 3", 5, 17)).size();
        assertEquals(295, total);
    }

    @Test
    void los_codigos_van_de_A01_a_E23_y_son_unicos_dentro_de_la_zona() {
        List<Casillero> casilleros = inicializador.generarCasilleros(new Zona(1, 1, "Zona 1", 5, 23));
        Set<String> codigos = new HashSet<>();
        casilleros.forEach(c -> codigos.add(c.getCodigo()));

        assertEquals(115, codigos.size());
        assertEquals("A01", casilleros.get(0).getCodigo());
        assertEquals("E23", casilleros.get(114).getCodigo());
        assertTrue(codigos.contains("C08"));
    }

    @Test
    void todos_los_clones_son_del_tipo_estandar_y_de_la_zona_indicada() {
        List<Casillero> casilleros = inicializador.generarCasilleros(new Zona(3, 2, "Zona 3", 5, 17));
        for (Casillero c : casilleros) {
            assertEquals(Casillero.TIPO_ESTANDAR, c.getTipo());
            assertEquals(3, c.getZonaId());
        }
        // el estado de cada clon es una instancia propia
        assertNotSame(casilleros.get(0).getEstado(), casilleros.get(1).getEstado());
        assertSame(casilleros.get(0).getTipo(), casilleros.get(1).getTipo());
    }
}
