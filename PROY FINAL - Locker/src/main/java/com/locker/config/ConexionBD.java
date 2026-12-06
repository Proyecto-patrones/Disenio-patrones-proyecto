package com.locker.config;

import com.locker.excepcion.AccesoDatosException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private final String url;
    private final String usuario;
    private final String clave;

    public ConexionBD(String url, String usuario, String clave) {
        this.url = url;
        this.usuario = usuario;
        this.clave = clave;
    }

    public Connection abrir() {
        try {
            return DriverManager.getConnection(url, usuario, clave);
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo conectar a la base de datos. "
                    + "Verifica que MySQL esté encendido y los datos de config.properties.", e);
        }
    }
}
