package com.safelocker.config;

import com.safelocker.excepcion.NegocioException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Lee config.properties (archivo local, fuera del repositorio).
 * No es un Singleton: la crea {@code Aplicacion} y se pasa a quien la necesita.
 */
public class Configuracion {

    private final Properties propiedades = new Properties();

    public Configuracion(Path archivo) {
        if (!Files.exists(archivo)) {
            throw new NegocioException("No se encontró el archivo " + archivo.toAbsolutePath()
                    + ".\nCopia config.example.properties como config.properties y completa los datos.");
        }
        try (InputStream entrada = Files.newInputStream(archivo)) {
            propiedades.load(new java.io.InputStreamReader(entrada, java.nio.charset.StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new NegocioException("No se pudo leer " + archivo.toAbsolutePath() + ".");
        }
    }

    public String obtener(String clave) {
        String valor = propiedades.getProperty(clave);
        return valor == null ? "" : valor.trim();
    }
}
