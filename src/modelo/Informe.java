package modelo;

import java.util.Arrays;

public final class Informe implements GrupoPalabras {
    private final Cancion cancion;
    private final Palabra[] palabras;
    private final Celda[][] matriz = new Celda[6][6];
    private final int apariciones;

    public Informe(Cancion cancion, Palabra[] palabras) {
        this.cancion = cancion;
        this.palabras = Arrays.copyOf(palabras, palabras.length);
        for (int fila = 0; fila < matriz.length; fila++) {
            for (int columna = 0; columna < matriz[fila].length; columna++) matriz[fila][columna] = new Celda();
        }
        int total = 0;
        for (Palabra palabra : this.palabras) {
            matriz[filaNivel(palabra.getNivel())][palabra.getBanda().ordinal()].agregar(palabra);
            total += palabra.getApariciones();
        }
        this.apariciones = total;
    }

    public static int filaNivel(int nivel) {
        if (nivel < 0 || nivel > 5) throw new IllegalArgumentException("Nivel inválido.");
        return nivel == 0 ? 5 : 5 - nivel;
    }
    public Cancion getCancion() { return cancion; }
    public Palabra[] getPalabras() { return Arrays.copyOf(palabras, palabras.length); }
    public int getCantidadUnicas() { return palabras.length; }
    public int getApariciones() { return apariciones; }
    public Celda getCelda(int fila, int columna) {
        if (fila < 0 || fila >= 6 || columna < 0 || columna >= 6) {
            throw new IllegalArgumentException("Fila y columna deben estar entre 1 y 6.");
        }
        return matriz[fila][columna];
    }
    public Palabra[] filtrar(Criterio criterio) {
        Palabra[] resultado = new Palabra[palabras.length];
        int cantidad = 0;
        for (Palabra palabra : palabras) if (criterio.acepta(palabra)) resultado[cantidad++] = palabra;
        return Arrays.copyOf(resultado, cantidad);
    }
    public int contarApariciones(Criterio criterio) {
        int total = 0;
        for (Palabra palabra : palabras) if (criterio.acepta(palabra)) total += palabra.getApariciones();
        return total;
    }
    public double porcentaje(Criterio criterio) {
        return apariciones == 0 ? 0.0 : contarApariciones(criterio) * 100.0 / apariciones;
    }
    @Override public String toString() {
        return cancion.getTitulo() + " · " + palabras.length + " únicas · " + apariciones + " apariciones";
    }
}
