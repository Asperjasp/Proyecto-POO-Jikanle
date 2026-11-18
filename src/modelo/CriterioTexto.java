package modelo;

import java.util.Locale;

public final class CriterioTexto extends Criterio {
    private final String consulta;

    public CriterioTexto(String consulta) {
        super("Buscar: " + consulta);
        if (consulta == null || consulta.isBlank()) throw new IllegalArgumentException("Escribe una búsqueda.");
        this.consulta = consulta.strip().toLowerCase(Locale.ROOT);
    }

    @Override public boolean acepta(Palabra palabra) {
        return palabra.getLema().toLowerCase(Locale.ROOT).contains(consulta)
                || palabra.getLectura().toLowerCase(Locale.ROOT).contains(consulta)
                || palabra.getEjemplo().toLowerCase(Locale.ROOT).contains(consulta);
    }
}
