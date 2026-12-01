package com.safelocker.falsos;

import com.safelocker.dao.CasilleroDAO;
import com.safelocker.modelo.casillero.Casillero;
import com.safelocker.modelo.casillero.EstadoCasillero;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Devuelve copias, como haría la base de datos (cada consulta crea objetos nuevos). */
public class CasilleroDAOEnMemoria implements CasilleroDAO {

    private final List<Casillero> guardados = new ArrayList<>();
    private long siguienteId = 1;

    @Override
    public List<Casillero> listarPorZona(long idZona) {
        return guardados.stream().filter(c -> c.getZonaId() == idZona).map(this::copiar).toList();
    }

    @Override
    public Optional<Casillero> buscarPorCodigo(long idZona, String codigo) {
        return guardados.stream().filter(c -> c.getZonaId() == idZona && c.getCodigo().equals(codigo))
                .findFirst().map(this::copiar);
    }

    /** Copia con el mismo id (el clon del Prototype nace con id 0). */
    private Casillero copiar(Casillero original) {
        Casillero copia = original.clone();
        copia.setId(original.getId());
        return copia;
    }

    @Override
    public int contarPorZona(long idZona) {
        return (int) guardados.stream().filter(c -> c.getZonaId() == idZona).count();
    }

    @Override
    public void insertarTodos(List<Casillero> casilleros) {
        casilleros.forEach(c -> {
            c.setId(siguienteId++);
            guardados.add(c);
        });
    }

    @Override
    public void actualizarEstado(long idCasillero, EstadoCasillero.Tipo tipo) {
        guardados.stream().filter(c -> c.getId() == idCasillero).forEach(c -> c.getEstado().setTipo(tipo));
    }

    public Casillero guardado(long idZona, String codigo) {
        return guardados.stream().filter(c -> c.getZonaId() == idZona && c.getCodigo().equals(codigo)).findFirst().orElseThrow();
    }
}
