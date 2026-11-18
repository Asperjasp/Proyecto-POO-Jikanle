package modelo;

/** Intervalos excluyentes: cada palabra ocupa exactamente una columna. */
public enum BandaFrecuencia {
    TOP_100("1–100", 1, 100),
    HASTA_1000("101–1.000", 101, 1_000),
    HASTA_5000("1.001–5.000", 1_001, 5_000),
    HASTA_10000("5.001–10.000", 5_001, 10_000),
    MAS_10000("10.001+", 10_001, Integer.MAX_VALUE),
    SIN_RANGO("Sin rango", 0, 0);

    private final String etiqueta;
    private final int minimo;
    private final int maximo;

    BandaFrecuencia(String etiqueta, int minimo, int maximo) {
        this.etiqueta = etiqueta;
        this.minimo = minimo;
        this.maximo = maximo;
    }

    public static BandaFrecuencia deRango(int rango) {
        if (rango < 0) throw new IllegalArgumentException("Rango inválido.");
        for (BandaFrecuencia banda : values()) {
            if (rango >= banda.minimo && rango <= banda.maximo) return banda;
        }
        throw new IllegalArgumentException("Rango inválido.");
    }

    @Override public String toString() { return etiqueta; }
}
