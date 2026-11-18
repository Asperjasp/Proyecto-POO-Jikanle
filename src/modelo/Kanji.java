package modelo;

import java.util.Arrays;

/** Carácter encontrado en las palabras de una lección; no es un diccionario de kanji. */
public final class Kanji {
    private final String simbolo;
    private Palabra[] palabras = new Palabra[2];
    private int cantidad;

    public Kanji(String simbolo) {
        if (simbolo == null || simbolo.codePointCount(0, simbolo.length()) != 1
                || Character.UnicodeScript.of(simbolo.codePointAt(0)) != Character.UnicodeScript.HAN) {
            throw new IllegalArgumentException("Se requiere un carácter Han.");
        }
        this.simbolo = simbolo;
    }

    public void registrarPalabra(Palabra palabra) {
        if (palabra == null) throw new IllegalArgumentException("La palabra es obligatoria.");
        for (int i = 0; i < cantidad; i++) {
            if (palabras[i] == palabra) return;
        }
        if (cantidad == palabras.length) palabras = Arrays.copyOf(palabras, cantidad * 2);
        palabras[cantidad++] = palabra;
    }

    public String getSimbolo() { return simbolo; }
    public Palabra[] getPalabras() { return Arrays.copyOf(palabras, cantidad); }
    @Override public String toString() { return simbolo + " · " + cantidad + " palabras de esta lección"; }
}
