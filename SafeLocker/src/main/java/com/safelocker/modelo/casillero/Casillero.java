package com.safelocker.modelo.casillero;

/**
 * Doble rol:
 * - PROTOTIPO del patrón Prototype (clon profundo con {@link #clone()}).
 * - HOJA del patrón Composite.
 * Todos los casilleros de la universidad son del mismo tipo estándar.
 */
public class Casillero implements ComponenteCasillero, Cloneable {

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

    /** Crea el casillero modelo (prototipo) de una zona. */
    public static Casillero modelo(long zonaId) {
        return new Casillero(0, zonaId, "A01", new EstadoCasillero(EstadoCasillero.Tipo.DISPONIBLE));
    }

    /** Operación del Prototype: copia profunda (el estado es una instancia distinta). */
    @Override
    public Casillero clone() {
        try {
            Casillero copia = (Casillero) super.clone();
            copia.id = 0;                       // el clon aún no está guardado
            copia.estado = estado.copiar();     // copia profunda del estado
            return copia;
        } catch (CloneNotSupportedException e) {
            throw new IllegalStateException(e); // no ocurre: implementa Cloneable
        }
    }

    /** Nombre del componente: su código (A01, B07...). */
    @Override
    public String getNombre() { return codigo; }

    @Override
    public int contarTotal() { return 1; }

    @Override
    public int contarDisponibles() {
        return estado.getTipo() == EstadoCasillero.Tipo.DISPONIBLE ? 1 : 0;
    }

    /** Fila 0-based a partir del código (A01 → 0). */
    public int getFila() { return codigo.charAt(0) - 'A'; }

    /** Columna 0-based a partir del código (A01 → 0). */
    public int getColumna() { return Integer.parseInt(codigo.substring(1)) - 1; }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getZonaId() { return zonaId; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getTipo() { return tipo; }
    public EstadoCasillero getEstado() { return estado; }
}
