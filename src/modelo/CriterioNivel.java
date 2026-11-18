package modelo;

public final class CriterioNivel extends Criterio {
    private final int nivel;

    public CriterioNivel(int nivel) {
        super(nivel == 0 ? "Sin clasificación JLPT" : "JLPT N" + nivel);
        if (nivel < 0 || nivel > 5) throw new IllegalArgumentException("Usa 0 o un nivel del 1 al 5.");
        this.nivel = nivel;
    }

    @Override public boolean acepta(Palabra palabra) { return palabra.getNivel() == nivel; }
}
