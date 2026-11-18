package modelo;

/** Ubicar caracteres en palabras reales de la canción. */
public final class LeccionKanji extends Leccion {
    public LeccionKanji(Informe informe, int nivelObjetivo) {
        super("Kanji en contexto", informe, nivelObjetivo);
    }

    @Override public String getObjetivo() { return "Identificar kanji dentro de palabras"; }

    @Override public String[] crearMaterial() {
        Kanji[] kanjis = getKanjis();
        String[] material = new String[kanjis.length];
        for (int i = 0; i < kanjis.length; i++) {
            StringBuilder linea = new StringBuilder(kanjis[i].getSimbolo()).append(" → ");
            Palabra[] palabras = kanjis[i].getPalabras();
            for (int j = 0; j < palabras.length; j++) {
                if (j > 0) linea.append(", ");
                linea.append(palabras[j].getLema());
            }
            material[i] = linea.toString();
        }
        return material;
    }
}
