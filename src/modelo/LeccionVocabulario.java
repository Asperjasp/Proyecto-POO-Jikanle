package modelo;

/** Repaso de lemas del nivel elegido, con lectura y frecuencia de corpus. */
public final class LeccionVocabulario extends Leccion {
    public LeccionVocabulario(Informe informe, int nivelObjetivo) {
        super("Vocabulario", informe, nivelObjetivo);
    }

    @Override public String getObjetivo() { return "Reconocer palabras y su lectura"; }

    @Override public String[] crearMaterial() {
        Palabra[] palabras = getPalabras();
        String[] material = new String[palabras.length];
        for (int i = 0; i < palabras.length; i++) {
            Palabra palabra = palabras[i];
            material[i] = palabra.getLema() + " ["
                    + (palabra.getLectura().isBlank() ? "lectura no disponible" : palabra.getLectura())
                    + "] · rango corpus "
                    + (palabra.getRango() == 0 ? "?" : palabra.getRango());
        }
        return material;
    }
}
