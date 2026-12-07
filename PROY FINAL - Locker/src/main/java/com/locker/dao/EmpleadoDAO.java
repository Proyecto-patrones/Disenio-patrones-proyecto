package com.locker.dao;

import com.locker.modelo.persona.UsuarioSistema;

import java.util.List;
import java.util.Optional;

public interface EmpleadoDAO extends PersonaDAO {

    Optional<UsuarioSistema> buscarPorDni(String dni);

    Optional<UsuarioSistema> buscarPorId(long id);

    List<UsuarioSistema> listar();

    void actualizar(UsuarioSistema empleado);

    void marcarEliminado(long id);

    boolean existeAdministradorActivo();
}
