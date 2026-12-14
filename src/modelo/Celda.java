package modelo;

import java.util.Arrays;

/** Celda de la matriz nivel × frecuencia; conserva referencias a las palabras. */
public final class Celda implements GrupoPalabras {
    private Palabra[] palabras = new Palabra[8];
    private int cantidad;
    private int apariciones;

    public void agregar(Palabra palabra) {
        if (cantidad == palabras.length) palabras = Arrays.copyOf(palabras, cantidad * 2);
        palabras[cantidad++] = palabra;
        apariciones += palabra.getApariciones();
    }
    public Palabra[] getPalabras() { return Arrays.copyOf(palabras, cantidad); }
    public int getCantidad() { return cantidad; }
    public int getApariciones() { return apariciones; }
    @Override public String toString() {
        return cantidad + (cantidad == 1 ? " única / " : " únicas / ")
                + apariciones + (apariciones == 1 ? " aparición" : " apariciones");
    }
}
