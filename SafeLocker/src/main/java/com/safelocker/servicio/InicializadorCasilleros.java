package com.safelocker.servicio;

import com.safelocker.dao.CasilleroDAO;
import com.safelocker.dao.UbicacionDAO;
import com.safelocker.modelo.casillero.Casillero;
import com.safelocker.modelo.casillero.Lugar;
import com.safelocker.modelo.casillero.Zona;

import java.util.ArrayList;
import java.util.List;

/**
 * Cliente del patrón Prototype: crea los casilleros de cada zona CLONANDO un casillero
 * modelo y cambiando solo el código. Se ejecuta al iniciar y solo crea lo que falta.
 */
public class InicializadorCasilleros {

    private final UbicacionDAO ubicacionDAO;
    private final CasilleroDAO casilleroDAO;

    public InicializadorCasilleros(UbicacionDAO ubicacionDAO, CasilleroDAO casilleroDAO) {
        this.ubicacionDAO = ubicacionDAO;
        this.casilleroDAO = casilleroDAO;
    }

    public void crearSiFaltan() {
        for (Lugar lugar : ubicacionDAO.listarLugares()) {
            for (Zona zona : lugar.getZonas()) {
                if (casilleroDAO.contarPorZona(zona.getId()) == 0) {
                    casilleroDAO.insertarTodos(generarCasilleros(zona));
                }
            }
        }
    }

    /** Clona el prototipo de la zona: filas A, B, C... × columnas 01, 02, 03... */
    public List<Casillero> generarCasilleros(Zona zona) {
        Casillero prototipo = Casillero.modelo(zona.getId());
        List<Casillero> casilleros = new ArrayList<>();
        for (int fila = 0; fila < zona.getFilas(); fila++) {
            for (int columna = 1; columna <= zona.getColumnas(); columna++) {
                Casillero clon = prototipo.clone();
                clon.setCodigo(String.format("%c%02d", (char) ('A' + fila), columna));
                casilleros.add(clon);
            }
        }
        return casilleros;
    }
}
