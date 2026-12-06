package com.locker.servicio;

import com.locker.dao.CasilleroDAO;
import com.locker.dao.UbicacionDAO;
import com.locker.modelo.casillero.Casillero;
import com.locker.modelo.casillero.Prototipo;
import com.locker.modelo.casillero.Sede;
import com.locker.modelo.casillero.Zona;

import java.util.ArrayList;
import java.util.List;

// Prototype: cliente. Guarda un prototipo (tipo Prototipo) y lo clona para crear los casilleros de cada zona
public class InicializadorCasilleros {

    private final UbicacionDAO ubicacionDAO;
    private final CasilleroDAO casilleroDAO;
    private Prototipo<Casillero> prototipo;

    public InicializadorCasilleros(UbicacionDAO ubicacionDAO, CasilleroDAO casilleroDAO) {
        this.ubicacionDAO = ubicacionDAO;
        this.casilleroDAO = casilleroDAO;
    }

    public void crearSiFaltan() {
        for (Sede sede : ubicacionDAO.listarSedes()) {
            for (Zona zona : sede.getZonas()) {
                if (casilleroDAO.contarPorZona(zona.getId()) == 0) {
                    casilleroDAO.insertarTodos(generarCasilleros(zona));
                }
            }
        }
    }

    public List<Casillero> generarCasilleros(Zona zona) {
        prototipo = Casillero.modelo(zona.getId());
        return invocarPrototipo(zona.getFilas(), zona.getColumnas());
    }

    // usa el prototipo: cada casillero nuevo es una copia (clone) del modelo con su propio codigo
    private List<Casillero> invocarPrototipo(int filas, int columnas) {
        List<Casillero> casilleros = new ArrayList<>();
        for (int fila = 0; fila < filas; fila++) {
            for (int columna = 1; columna <= columnas; columna++) {
                Casillero clon = prototipo.clone();
                clon.setCodigo(String.format("%c%02d", (char) ('A' + fila), columna));
                casilleros.add(clon);
            }
        }
        return casilleros;
    }
}
