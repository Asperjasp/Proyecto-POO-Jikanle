package datos;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import servicio.TextoJapones;

/** Datos en arreglos. Las búsquedas lineales son deliberadamente sencillas para E2. */
public final class Lexico {
    private final String[][] niveles;
    private final String[][] frecuencias;

    public Lexico(Path archivoNiveles, Path archivoFrecuencias) throws IOException {
        niveles = cargar(archivoNiveles, 3);
        frecuencias = cargar(archivoFrecuencias, 2);
        if (niveles.length == 0 || frecuencias.length == 0) throw new IOException("Los diccionarios están vacíos.");
    }

    private static String[][] cargar(Path archivo, int columnas) throws IOException {
        String[][] filas = new String[1024][];
        int cantidad = 0;
        int numero = 0;
        try (BufferedReader lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                numero++;
                if (linea.startsWith("# ") || linea.isBlank()) continue;
                String[] campos = linea.split("\t", -1);
                if (campos.length != columnas || campos[0].isBlank()) {
                    throw new IOException("Fila inválida en " + archivo + ":" + numero);
                }
                try {
                    int valor = Integer.parseInt(campos[columnas - 1]);
                    if (valor < 1 || (columnas == 3 && valor > 5)) throw new NumberFormatException();
                } catch (NumberFormatException e) {
                    throw new IOException("Número inválido en " + archivo + ":" + numero, e);
                }
                campos[0] = TextoJapones.normalizar(campos[0]);
                if (columnas == 3) campos[1] = TextoJapones.hiragana(campos[1]);
                if (cantidad == filas.length) filas = Arrays.copyOf(filas, cantidad * 2);
                filas[cantidad++] = campos;
            }
        }
        return Arrays.copyOf(filas, cantidad);
    }

    /** No se adivina por homófonos; coincidencias de niveles en conflicto quedan sin clasificar. */
    public int buscarNivel(String lema, String lectura) {
        String forma = TextoJapones.normalizar(lema);
        String kana = TextoJapones.hiragana(lectura);
        int nivelForma = 0;
        int nivelLectura = 0;
        boolean conflictoForma = false;
        boolean conflictoLectura = false;
        for (String[] fila : niveles) {
            if (!fila[0].equals(forma)) continue;
            int nivel = Integer.parseInt(fila[2]);
            if (nivelForma != 0 && nivelForma != nivel) conflictoForma = true;
            nivelForma = nivel;
            if (!kana.isEmpty() && fila[1].equals(kana)) {
                if (nivelLectura != 0 && nivelLectura != nivel) conflictoLectura = true;
                nivelLectura = nivel;
            }
        }
        if (nivelLectura != 0) return conflictoLectura ? 0 : nivelLectura;
        // Si hay lectura pero no coincide, no asignamos un sentido de otro homógrafo.
        if (!kana.isEmpty()) return 0;
        return conflictoForma ? 0 : nivelForma;
    }

    /** El rango pertenece a la forma escrita en este corpus, no a una lista universal. */
    public int buscarRango(String lema) {
        String forma = TextoJapones.normalizar(lema);
        int mejor = 0;
        for (String[] fila : frecuencias) {
            if (fila[0].equals(forma)) {
                int rango = Integer.parseInt(fila[1]);
                if (mejor == 0 || rango < mejor) mejor = rango;
            }
        }
        return mejor;
    }

    public int getCantidadNiveles() { return niveles.length; }
    public int getCantidadFrecuencias() { return frecuencias.length; }
    @Override public String toString() {
        return niveles.length + " grafías JLPT · " + frecuencias.length + " registros de frecuencia";
    }
}
