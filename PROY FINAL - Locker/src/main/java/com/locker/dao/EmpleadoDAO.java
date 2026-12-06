package com.locker.dao;

import com.locker.modelo.persona.Empleado;

import java.util.List;
import java.util.Optional;

public interface EmpleadoDAO extends PersonaDAO {

    Optional<Empleado> buscarPorDni(String dni);

    Optional<Empleado> buscarPorId(long id);

    List<Empleado> listar();

    void actualizar(Empleado empleado);

    void marcarEliminado(long id);

    boolean existeAdministradorActivo();
}
