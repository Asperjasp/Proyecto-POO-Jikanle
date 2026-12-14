package modelo;

import java.util.Locale;
import servicio.TextoJapones;
import servicio.RomajiJapones;

public final class CriterioTexto extends Criterio {
    private final String consulta;

    public CriterioTexto(String consulta) {
        super("Buscar: " + consulta);
        if (consulta == null || consulta.isBlank()) throw new IllegalArgumentException("Escribe una búsqueda.");
        this.consulta = normalizarBusqueda(consulta.strip());
    }

    @Override public boolean acepta(Palabra palabra) {
        return normalizarBusqueda(palabra.getLema()).contains(consulta)
                || normalizarBusqueda(palabra.getLectura()).contains(consulta)
                || normalizarBusqueda(palabra.getEjemplo()).contains(consulta)
                || RomajiJapones.convertir(palabra.getLectura()).contains(consulta)
                || RomajiJapones.convertir(palabra.getLema()).contains(consulta);
    }

    private static String normalizarBusqueda(String texto) {
        return TextoJapones.hiragana(texto).toLowerCase(Locale.ROOT);
    }
}
