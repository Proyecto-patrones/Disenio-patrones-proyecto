package com.locker.dao.mysql;

import com.locker.config.ConexionBD;
import com.locker.excepcion.AccesoDatosException;

import java.sql.Connection;
import java.sql.SQLException;

abstract class DAOMySQL {

    private final ConexionBD conexionBD;

    protected DAOMySQL(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
    }

    protected Connection abrir() {
        return conexionBD.abrir();
    }

    protected AccesoDatosException error(SQLException e) {
        return new AccesoDatosException("Ocurrió un error al acceder a la base de datos.", e);
    }
}
