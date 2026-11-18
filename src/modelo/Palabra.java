package modelo;

/** Una entrada única por lema + lectura. Nivel 0 y rango 0 significan desconocido. */
public final class Palabra {
    private final String lema;
    private final String lectura;
    private final String ejemplo;
    private final int nivel;
    private final int rango;
    private int apariciones;

    public Palabra(Token token, int nivel, int rango) {
        if (nivel < 0 || nivel > 5 || rango < 0) throw new IllegalArgumentException("Clasificación inválida.");
        this.lema = token.getLema();
        this.lectura = token.getLectura();
        this.ejemplo = token.getSuperficie();
        this.nivel = nivel;
        this.rango = rango;
        this.apariciones = 1;
    }

    public void registrarAparicion() { apariciones++; }
    public boolean corresponde(Token token) {
        return lema.equals(token.getLema()) && lectura.equals(token.getLectura());
    }
    public String getLema() { return lema; }
    public String getLectura() { return lectura; }
    public String getEjemplo() { return ejemplo; }
    public int getNivel() { return nivel; }
    public int getRango() { return rango; }
    public int getApariciones() { return apariciones; }
    public BandaFrecuencia getBanda() { return BandaFrecuencia.deRango(rango); }
    public String getEtiquetaNivel() { return nivel == 0 ? "Sin JLPT" : "N" + nivel; }
    @Override public String toString() {
        return String.format("%s [%s] · %s · rango %s · %d apariciones",
                lema, lectura, getEtiquetaNivel(), rango == 0 ? "?" : rango, apariciones);
    }
}
