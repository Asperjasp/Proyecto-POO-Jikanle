package modelo;

/** Una aparición: forma escrita, lema y lectura para distinguir homógrafos. */
public final class Token {
    private final String superficie;
    private final String lema;
    private final String lectura;
    private final String categoria;

    public Token(String superficie, String lema, String lectura, String categoria) {
        if (superficie == null || superficie.isBlank()) throw new IllegalArgumentException("Token vacío.");
        this.superficie = superficie;
        this.lema = lema == null || lema.isBlank() ? superficie : lema;
        this.lectura = lectura == null ? "" : lectura;
        this.categoria = categoria == null ? "" : categoria;
    }

    public String getSuperficie() { return superficie; }
    public String getLema() { return lema; }
    public String getLectura() { return lectura; }
    public String getCategoria() { return categoria; }
    @Override public String toString() { return superficie + " → " + lema; }
}
