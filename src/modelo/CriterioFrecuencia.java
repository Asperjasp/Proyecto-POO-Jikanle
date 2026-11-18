package modelo;

/** Top acumulado; top 1.000 incluye las palabras del top 100. */
public final class CriterioFrecuencia extends Criterio {
    private final int limite;

    public CriterioFrecuencia(int limite) {
        super("Top " + limite + " del corpus");
        if (limite < 1) throw new IllegalArgumentException("El límite debe ser positivo.");
        this.limite = limite;
    }

    @Override public boolean acepta(Palabra palabra) {
        return palabra.getRango() > 0 && palabra.getRango() <= limite;
    }
}
