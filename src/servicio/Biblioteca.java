package servicio;

import datos.Lexico;
import excepciones.LetraInvalidaException;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import modelo.*;
import persistencia.ArchivoCanciones;
import persistencia.ArchivoCanciones.Entrada;

/** Operaciones de la aplicación de escritorio, independientes de Swing. */
public final class Biblioteca {
    private final Lexico lexico;
    private final ArchivoCanciones archivo;
    private final ArrayList<Entrada> historial;
    private Informe actual;
    private int analisis;
    private int apariciones;

    public Biblioteca(Lexico lexico, Path ruta) throws IOException {
        this.lexico = lexico;
        archivo = new ArchivoCanciones(ruta);
        historial = archivo.cargar();
    }

    public List<Entrada> historial() { return List.copyOf(historial); }
    public Informe actual() { return actual; }
    public String sesion() { return analisis + " análisis  ·  " + apariciones + " apariciones"; }

    private Informe procesar(Entrada entrada) throws IOException {
        Segmentador modo = entrada.automatico() ? Segmentador.automatico() : new SegmentadorEspaciado();
        Informe informe = new Analizador(lexico, modo).analizar(entrada.cancion());
        if (informe.getCantidadUnicas() == 0)
            throw new LetraInvalidaException("Incluye al menos una palabra japonesa.");
        return informe;
    }

    public void abrir(Entrada entrada) throws IOException { actual = procesar(entrada); }

    public void analizar(String titulo, String letra, boolean automatico) throws IOException {
        Entrada entrada = new Entrada(new Cancion(titulo, letra), automatico);
        Informe nuevo = procesar(entrada);
        // Solo cambiar el informe visible si también se pudo guardar.
        ArrayList<Entrada> copia = new ArrayList<>(historial);
        copia.removeIf(e -> e.automatico() == automatico
                && e.cancion().getTitulo().equals(entrada.cancion().getTitulo())
                && e.cancion().getLetra().equals(letra));
        copia.add(0, entrada);
        archivo.guardar(copia);
        historial.clear();
        historial.addAll(copia);
        actual = nuevo;
        analisis++;
        apariciones += nuevo.getApariciones();
    }

    public Criterio[] criterios() {
        return new Criterio[] {new CriterioNivel(5), new CriterioNivel(4), new CriterioNivel(3),
            new CriterioNivel(2), new CriterioNivel(1), new CriterioNivel(0),
            new CriterioFrecuencia(100), new CriterioFrecuencia(1000),
            new CriterioFrecuencia(5000), new CriterioFrecuencia(10000)};
    }

    public Object[][] resumen() {
        Criterio[] filtros = criterios();
        Object[][] filas = new Object[filtros.length][];
        for (int i = 0; i < filtros.length; i++) {
            Criterio c = filtros[i];
            filas[i] = new Object[] {c.getNombre(), actual.filtrar(c).length,
                actual.contarApariciones(c), String.format("%.1f %%", actual.porcentaje(c))};
        }
        return filas;
    }

    public Palabra[] buscar(GrupoPalabras grupo, Criterio filtro, String texto) {
        Criterio consulta = texto.isBlank() ? null : new CriterioTexto(texto);
        ArrayList<Palabra> resultado = new ArrayList<>();
        for (Palabra p : grupo.getPalabras()) {
            if ((filtro == null || filtro.acepta(p)) && (consulta == null || consulta.acepta(p)))
                resultado.add(p);
        }
        return resultado.toArray(new Palabra[0]);
    }

    public String material(int nivel) {
        Leccion[] lecciones = {new LeccionVocabulario(actual, nivel),
            new LeccionKanji(actual, nivel), new LeccionRepaso(actual, nivel)};
        StringBuilder texto = new StringBuilder();
        for (Leccion l : lecciones) {
            texto.append(l.getTitulo()).append("   /   ").append(l.getObjetivo()).append("\n");
            String[] lineas = l.crearMaterial();
            texto.append(lineas.length == 0 ? "Sin ejemplos para este nivel." : String.join("\n", lineas));
            texto.append("\n\n");
        }
        return texto.toString();
    }
}
