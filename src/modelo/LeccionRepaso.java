package modelo;

import java.util.Arrays;

/** Prioriza vocabulario que se repite en la canción. */
public final class LeccionRepaso extends Leccion {
    public LeccionRepaso(Informe informe, int nivelObjetivo) {
        super("Repaso del estribillo", informe, nivelObjetivo);
    }

    @Override public String getObjetivo() { return "Practicar palabras repetidas"; }

    @Override public String[] crearMaterial() {
        Palabra[] palabras = getPalabras();
        // getPalabras devuelve una copia, así el informe conserva el orden de la letra.
        Arrays.sort(palabras, (a, b) -> Integer.compare(b.getApariciones(), a.getApariciones()));
        String[] material = new String[palabras.length];
        int cantidad = 0;
        for (Palabra palabra : palabras) {
            if (palabra.getApariciones() >= 2) {
                material[cantidad++] = palabra.getLema() + " · " + palabra.getApariciones() + " veces";
            }
        }
        return Arrays.copyOf(material, cantidad);
    }
}
