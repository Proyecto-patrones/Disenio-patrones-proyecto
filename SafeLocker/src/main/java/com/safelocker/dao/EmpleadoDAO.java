package com.safelocker.dao;

import com.safelocker.modelo.persona.Empleado;

import java.util.List;
import java.util.Optional;

public interface EmpleadoDAO extends PersonaDAO {

    Optional<Empleado> buscarPorDni(String dni);

    Optional<Empleado> buscarPorId(long id);

    /** Lista los empleados no eliminados. */
    List<Empleado> listar();

    void actualizar(Empleado empleado);

    /** Borrado lógico: cambia el estado a ELIMINADO. */
    void marcarEliminado(long id);

    boolean existeAdministradorActivo();
}
