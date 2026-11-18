package modelo;

/** Catálogo polimórfico de criterios que usa el editor de contenido. */
public abstract class Criterio {
    private final String nombre;

    protected Criterio(String nombre) { this.nombre = nombre; }
    public String getNombre() { return nombre; }
    public abstract boolean acepta(Palabra palabra);
    @Override public String toString() { return nombre; }
}
