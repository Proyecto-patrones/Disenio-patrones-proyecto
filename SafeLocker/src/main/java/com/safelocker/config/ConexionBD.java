package com.safelocker.config;

import com.safelocker.excepcion.AccesoDatosException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Fábrica de conexiones JDBC. Clase normal (NO Singleton): se crea una vez en
 * {@code Aplicacion} y se inyecta por constructor en cada DAO (DIP).
 */
public class ConexionBD {

    private final String url;
    private final String usuario;
    private final String clave;

    public ConexionBD(String url, String usuario, String clave) {
        this.url = url;
        this.usuario = usuario;
        this.clave = clave;
    }

    /** Abre una conexión nueva; quien la pide la cierra (try-with-resources). */
    public Connection abrir() {
        try {
            return DriverManager.getConnection(url, usuario, clave);
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo conectar a la base de datos. "
                    + "Verifica que MySQL esté encendido y los datos de config.properties.", e);
        }
    }
}
