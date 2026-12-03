package com.locker.servicio;

import com.locker.servicio.Paginador;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PaginadorTest {

    private Paginador<Integer> de(int cantidad) {
        return new Paginador<>(IntStream.rangeClosed(1, cantidad).boxed().toList(), 10);
    }

    @Test
    void veinticinco_elementos_son_3_paginas_de_10_10_y_5() {
        Paginador<Integer> p = de(25);
        assertEquals(3, p.totalPaginas());
        assertEquals(10, p.pagina(1).size());
        assertEquals(10, p.pagina(2).size());
        assertEquals(List.of(21, 22, 23, 24, 25), p.pagina(3));
    }

    @Test
    void un_multiplo_exacto_no_crea_una_pagina_vacia() {
        assertEquals(2, de(20).totalPaginas());
        assertEquals(1, de(10).totalPaginas());
    }

    @Test
    void sin_datos_hay_una_pagina_vacia() {
        Paginador<Integer> p = de(0);
        assertEquals(1, p.totalPaginas());
        assertTrue(p.pagina(1).isEmpty());
    }

    @Test
    void los_numeros_fuera_de_rango_se_ajustan_a_la_primera_o_la_ultima() {
        Paginador<Integer> p = de(25);
        assertEquals(1, p.ajustar(0));
        assertEquals(1, p.ajustar(-4));
        assertEquals(3, p.ajustar(99));
        assertEquals(p.pagina(3), p.pagina(99));
    }

    @Test
    void el_primer_indice_permite_numerar_las_filas_sin_reiniciar() {
        Paginador<Integer> p = de(25);
        assertEquals(0, p.primerIndice(1));
        assertEquals(10, p.primerIndice(2));
        assertEquals(20, p.primerIndice(3));
    }

    @Test
    void rechaza_tamano_de_pagina_invalido() {
        assertThrows(IllegalArgumentException.class, () -> new Paginador<>(List.of(), 0));
    }
}
