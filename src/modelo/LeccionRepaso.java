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
        String[] material = new String[palabras.length];
        int cantidad = 0;
        for (Palabra palabra : palabras) {
            if (palabra.getApariciones() >= 2) {
                material[cantidad++] = palabra.getLema() + " · " + palabra.getApariciones() + " veces";
            }
        }
        // EJERCICIO PARA EL ESTUDIANTE: ordena las palabras repetidas de mayor
        // a menor número de apariciones con arreglos y ciclos, antes de crear
        // cada línea. Pista y prueba específica: docs/ejercicio.md.
        return Arrays.copyOf(material, cantidad);
    }
}
