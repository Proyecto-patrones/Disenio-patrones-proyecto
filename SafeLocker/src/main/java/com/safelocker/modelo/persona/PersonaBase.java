package com.safelocker.modelo.persona;

/** Datos comunes de Alumno y Empleado (evita repetirlos: DRY). */
public abstract class PersonaBase implements Persona {

    private long id;
    private String dni;
    private String nombres;
    private String apellidos;
    private String telefono;
    private EstadoPersona estado;

    protected PersonaBase(long id, String dni, String nombres, String apellidos,
                          String telefono, EstadoPersona estado) {
        this.id = id;
        this.dni = dni;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.telefono = telefono;
        this.estado = estado;
    }

    @Override
    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }

    @Override
    public long getId() { return id; }

    @Override
    public void setId(long id) { this.id = id; }

    @Override
    public String getDni() { return dni; }

    public void setDni(String dni) { this.dni = dni; }

    @Override
    public String getNombres() { return nombres; }

    public void setNombres(String nombres) { this.nombres = nombres; }

    @Override
    public String getApellidos() { return apellidos; }

    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    @Override
    public String getTelefono() { return telefono; }

    public void setTelefono(String telefono) { this.telefono = telefono; }

    @Override
    public EstadoPersona getEstado() { return estado; }

    public void setEstado(EstadoPersona estado) { this.estado = estado; }
}
