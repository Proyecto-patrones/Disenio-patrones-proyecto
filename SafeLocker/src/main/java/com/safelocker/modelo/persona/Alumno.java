package com.safelocker.modelo.persona;

/** Producto concreto del Factory Method (como "Camion"): estudiante al que se le reserva un casillero. */
public class Alumno extends PersonaBase {

    private final String codigoEstudiante;
    private final String correo;
    private final String carrera;

    public Alumno(long id, String codigoEstudiante, String dni, String nombres, String apellidos,
                  String telefono, String correo, String carrera, EstadoPersona estado) {
        super(id, dni, nombres, apellidos, telefono, estado);
        this.codigoEstudiante = codigoEstudiante;
        this.correo = correo;
        this.carrera = carrera;
    }

    @Override
    public String getTipo() { return "ALUMNO"; }

    public String getCodigoEstudiante() { return codigoEstudiante; }
    public String getCorreo() { return correo; }
    public String getCarrera() { return carrera; }
}
