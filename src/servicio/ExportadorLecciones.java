package servicio;

import modelo.Palabra;

/** Exportación sin dependencias externas; no escribe ni modifica el historial. */
public final class ExportadorLecciones {
    private ExportadorLecciones() { }

    public static String texto(String titulo, String nivel, String material) {
        return "Jikanle LyricLab - Lección de vocabulario\n"
                + "Canción: " + titulo + "\n"
                + "Nivel JLPT: " + nivel + "\n\n"
                + material + "\n";
    }

    /** CSV UTF-8 con BOM para facilitar su apertura en hojas de cálculo. */
    public static String csv(Palabra[] palabras) {
        StringBuilder sb = new StringBuilder("\uFEFFLema,Lectura,JLPT,Rango Leeds,Apariciones,Primera forma\n");
        for (Palabra p : palabras) {
            sb.append(campo(p.getLema())).append(',')
              .append(campo(p.getLectura())).append(',')
              .append(campo(p.getEtiquetaNivel())).append(',')
              .append(p.getRango() == 0 ? "" : p.getRango()).append(',')
              .append(p.getApariciones()).append(',')
              .append(campo(p.getEjemplo())).append('\n');
        }
        return sb.toString();
    }

    private static String campo(String valor) {
        String seguro = valor == null ? "" : valor;
        // Evita que hojas de cálculo interpreten campos de texto como fórmulas.
        String inicio = seguro.stripLeading();
        if (!inicio.isEmpty() && "=+-@".indexOf(inicio.charAt(0)) >= 0) seguro = "'" + seguro;
        return "\"" + seguro.replace("\"", "\"\"") + "\"";
    }
}
