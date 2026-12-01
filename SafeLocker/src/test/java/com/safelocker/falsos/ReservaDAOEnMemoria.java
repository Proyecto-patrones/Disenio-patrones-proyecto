package com.safelocker.falsos;

import com.safelocker.dao.ReservaDAO;
import com.safelocker.modelo.reserva.Reserva;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class ReservaDAOEnMemoria implements ReservaDAO {

    private static final Set<String> VIGENTES = Set.of("PENDIENTE", "ACTIVA", "TIEMPO_CUMPLIDO");

    private final List<Reserva> reservas = new ArrayList<>();
    private long siguienteId = 1;

    @Override
    public long insertar(Reserva reserva) {
        reserva.setId(siguienteId++);
        reservas.add(reserva);
        return reserva.getId();
    }

    @Override
    public void actualizarEstado(Reserva reserva) {
        // mismo objeto en la lista: ya está al día
    }

    @Override
    public Optional<Reserva> buscarVigentePorAlumno(String codigoEstudiante) {
        return listarVigentes().stream()
                .filter(r -> r.getAlumno().getCodigoEstudiante().equals(codigoEstudiante)).findFirst();
    }

    @Override
    public List<Reserva> listarVigentes() {
        return reservas.stream().filter(r -> VIGENTES.contains(r.getEstado().nombre())).toList();
    }

    @Override
    public List<Reserva> listarPendientesDelDia(LocalDate dia) {
        return reservas.stream().filter(r -> r.getEstado().nombre().equals("PENDIENTE") && r.getFecha().equals(dia))
                .sorted(java.util.Comparator.comparing(Reserva::getInicio)).toList();
    }

    @Override
    public int contarPorEstado(String nombreEstado) {
        return (int) reservas.stream().filter(r -> r.getEstado().nombre().equals(nombreEstado)).count();
    }

    @Override
    public boolean existenReservasDePersona(long idPersona) {
        return reservas.stream().anyMatch(r -> r.getAlumno().getId() == idPersona || r.getEmpleadoId() == idPersona);
    }
}
