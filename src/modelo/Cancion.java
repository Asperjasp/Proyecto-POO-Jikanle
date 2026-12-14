package modelo;

import excepciones.LetraInvalidaException;

/** Texto de trabajo; no descarga letras ni necesita una cuenta. */
public final class Cancion {
    public static final int MAX_CARACTERES = 50_000;
    private final String titulo;
    private final String letra;

    public Cancion(String titulo, String letra) {
        if (titulo == null || titulo.isBlank()) throw new LetraInvalidaException("Escribe un título.");
        if (letra == null || letra.isBlank()) throw new LetraInvalidaException("La letra está vacía.");
        if (letra.length() > MAX_CARACTERES) throw new LetraInvalidaException("Máximo 50.000 caracteres por canción.");
        this.titulo = titulo.strip();
        this.letra = letra;
    }

    public String getTitulo() { return titulo; }
    public String getLetra() { return letra; }
    @Override public String toString() { return titulo + " (" + letra.length() + " caracteres)"; }
}
