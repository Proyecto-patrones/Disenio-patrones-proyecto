package com.safelocker.dao.mysql;

import com.safelocker.config.ConexionBD;
import com.safelocker.excepcion.AccesoDatosException;

import java.sql.Connection;
import java.sql.SQLException;

/** Base común de los DAO MySQL: guarda la ConexionBD recibida por constructor (DIP). */
abstract class DAOMySQL {

    private final ConexionBD conexionBD;

    protected DAOMySQL(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
    }

    protected Connection abrir() {
        return conexionBD.abrir();
    }

    /** Convierte SQLException en una excepción propia para no filtrar JDBC hacia arriba. */
    protected AccesoDatosException error(SQLException e) {
        return new AccesoDatosException("Ocurrió un error al acceder a la base de datos.", e);
    }
}
