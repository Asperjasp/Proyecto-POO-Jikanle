package modelo;

import java.util.Arrays;

/** Material didáctico construido a partir de un análisis de una canción. */
public abstract class Leccion {
    private final String titulo;
    private final Cancion cancion;
    private final int nivelObjetivo;
    private final Palabra[] palabras;
    private final Kanji[] kanjis;

    protected Leccion(String titulo, Informe informe, int nivelObjetivo) {
        if (titulo == null || titulo.isBlank() || informe == null) {
            throw new IllegalArgumentException("Título e informe son obligatorios.");
        }
        if (nivelObjetivo < 1 || nivelObjetivo > 5) {
            throw new IllegalArgumentException("El nivel objetivo debe estar entre N1 y N5.");
        }
        this.titulo = titulo;
        this.cancion = informe.getCancion();
        this.nivelObjetivo = nivelObjetivo;
        // Son palabras clasificadas a ese nivel, no todas las que un estudiante ya conocería.
        this.palabras = informe.filtrar(new CriterioNivel(nivelObjetivo));
        this.kanjis = extraerKanji(palabras);
    }

    private static Kanji[] extraerKanji(Palabra[] palabras) {
        Kanji[] encontrados = new Kanji[8];
        int cantidad = 0;
        for (Palabra palabra : palabras) {
            String lema = palabra.getLema();
            for (int i = 0; i < lema.length();) {
                int codigo = lema.codePointAt(i);
                i += Character.charCount(codigo);
                if (Character.UnicodeScript.of(codigo) != Character.UnicodeScript.HAN) continue;
                String simbolo = new String(Character.toChars(codigo));
                Kanji kanji = null;
                for (int j = 0; j < cantidad; j++) {
                    if (encontrados[j].getSimbolo().equals(simbolo)) {
                        kanji = encontrados[j];
                        break;
                    }
                }
                if (kanji == null) {
                    if (cantidad == encontrados.length) encontrados = Arrays.copyOf(encontrados, cantidad * 2);
                    kanji = new Kanji(simbolo);
                    encontrados[cantidad++] = kanji;
                }
                kanji.registrarPalabra(palabra);
            }
        }
        return Arrays.copyOf(encontrados, cantidad);
    }

    public String getTitulo() { return titulo; }
    public Cancion getCancion() { return cancion; }
    public int getNivelObjetivo() { return nivelObjetivo; }
    public Palabra[] getPalabras() { return Arrays.copyOf(palabras, palabras.length); }
    public Kanji[] getKanjis() { return Arrays.copyOf(kanjis, kanjis.length); }
    public abstract String getObjetivo();
    public abstract String[] crearMaterial();
    @Override public String toString() {
        return titulo + " · " + cancion.getTitulo() + " · N" + nivelObjetivo + " · " + getObjetivo();
    }
}
