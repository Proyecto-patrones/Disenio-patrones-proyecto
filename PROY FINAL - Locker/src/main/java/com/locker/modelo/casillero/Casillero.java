package com.locker.modelo.casillero;

// Prototype: prototipo concreto, se copia con clone(). Tambien es la hoja del Composite
public class Casillero implements Prototipo<Casillero>, ComponenteCasillero, Cloneable {

    public static final String TIPO_ESTANDAR = "ESTANDAR";

    private long id;
    private final long zonaId;
    private String codigo;
    private final String tipo = TIPO_ESTANDAR;
    private EstadoCasillero estado;

    public Casillero(long id, long zonaId, String codigo, EstadoCasillero estado) {
        this.id = id;
        this.zonaId = zonaId;
        this.codigo = codigo;
        this.estado = estado;
    }

    public static Casillero modelo(long zonaId) {
        return new Casillero(0, zonaId, "A01", new EstadoCasillero(EstadoCasillero.Tipo.DISPONIBLE));
    }

    @Override
    public Casillero clone() {
        try {
            Casillero copia = (Casillero) super.clone();
            copia.id = 0;
            copia.estado = estado.copiar();
            return copia;
        } catch (CloneNotSupportedException e) {
            throw new IllegalStateException(e);
        }
    }

    
    
    @Override
    public String getNombre() { return codigo; }

    @Override
    public void mostrar(String sangria) {
        System.out.println(sangria + "[CAS] " + codigo + " (" + estado.getTipo() + ")");
    }

    @Override
    public int contarTotal() { return 1; }

    @Override
    public int contarDisponibles() {
        return estado.getTipo() == EstadoCasillero.Tipo.DISPONIBLE ? 1 : 0;
    }

    public int getFila() { return codigo.charAt(0) - 'A'; }

    public int getColumna() { return Integer.parseInt(codigo.substring(1)) - 1; }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getZonaId() { return zonaId; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getTipo() { return tipo; }
    public EstadoCasillero getEstado() { return estado; }
}
