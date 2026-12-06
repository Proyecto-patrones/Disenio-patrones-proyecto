package com.locker.falsos;

import com.locker.modelo.persona.Persona;
import com.locker.dao.EmpleadoDAO;
import com.locker.modelo.persona.UsuarioSistema;
import com.locker.modelo.persona.EstadoPersona;
import com.locker.modelo.persona.PersonaBase;
import com.locker.modelo.persona.Rol;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EmpleadoDAOEnMemoria implements EmpleadoDAO {

    private final List<UsuarioSistema> empleados = new ArrayList<>();
    private long siguienteId = 1;

    @Override
    public long insertar(Persona persona) {
        UsuarioSistema empleado = (UsuarioSistema) persona;
        empleado.setId(siguienteId++);
        empleados.add(empleado);
        return empleado.getId();
    }

    @Override
    public boolean existeDni(String dni, Long idExcluido) {
        return empleados.stream().anyMatch(e -> e.getDni().equals(dni)
                && (idExcluido == null || e.getId() != idExcluido));
    }

    @Override
    public Optional<UsuarioSistema> buscarPorDni(String dni) {
        return empleados.stream().filter(e -> e.getDni().equals(dni)).findFirst();
    }

    @Override
    public Optional<UsuarioSistema> buscarPorId(long id) {
        return empleados.stream().filter(e -> e.getId() == id).findFirst();
    }

    @Override
    public List<UsuarioSistema> listar() {
        return empleados.stream().filter(e -> e.getEstado() != EstadoPersona.ELIMINADO).toList();
    }

    @Override
    public void actualizar(UsuarioSistema empleado) {
        empleados.replaceAll(e -> e.getId() == empleado.getId() ? empleado : e);
    }

    @Override
    public void marcarEliminado(long id) {
        buscarPorId(id).ifPresent(e -> ((PersonaBase) e).setEstado(EstadoPersona.ELIMINADO));
    }

    @Override
    public boolean existeAdministradorActivo() {
        return empleados.stream().anyMatch(e -> e.getRol() == Rol.ADMINISTRADOR && e.getEstado() == EstadoPersona.ACTIVO);
    }
}
