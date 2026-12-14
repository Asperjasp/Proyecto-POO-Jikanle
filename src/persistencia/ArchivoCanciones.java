package persistencia;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import modelo.Cancion;

/** Conserva el texto original y el modo. Los informes se reconstruyen al abrirlos. */
public final class ArchivoCanciones {
    public record Entrada(Cancion cancion, boolean automatico) {
        @Override public String toString() { return cancion.getTitulo(); }
    }

    private final Path archivo;

    public ArchivoCanciones(Path archivo) { this.archivo = archivo.toAbsolutePath(); }

    public static Cancion leerTexto(Path ruta) throws IOException {
        if (Files.size(ruta) > 300_000) throw new IOException("El archivo supera los 300 kB.");
        return new Cancion(ruta.getFileName().toString(), Files.readString(ruta));
    }

    public ArrayList<Entrada> cargar() throws IOException {
        ArrayList<Entrada> entradas = new ArrayList<>();
        if (Files.notExists(archivo)) return entradas;
        Properties datos = new Properties();
        try (Reader lector = Files.newBufferedReader(archivo)) {
            datos.load(lector);
            int cantidad = Integer.parseInt(datos.getProperty("cantidad"));
            if (cantidad < 0) throw new IllegalArgumentException();
            for (int i = 0; i < cantidad; i++) {
                String modo = datos.getProperty(i + ".auto");
                if (!"true".equals(modo) && !"false".equals(modo)) throw new IllegalArgumentException();
                Cancion c = new Cancion(datos.getProperty(i + ".titulo"), datos.getProperty(i + ".letra"));
                entradas.add(new Entrada(c, Boolean.parseBoolean(modo)));
            }
        } catch (IllegalArgumentException e) {
            throw new IOException("Historial dañado. Revisa " + archivo + " antes de continuar.", e);
        }
        return entradas;
    }

    public void guardar(List<Entrada> entradas) throws IOException {
        Properties datos = new Properties();
        datos.setProperty("cantidad", Integer.toString(entradas.size()));
        for (int i = 0; i < entradas.size(); i++) {
            Entrada entrada = entradas.get(i);
            datos.setProperty(i + ".titulo", entrada.cancion().getTitulo());
            datos.setProperty(i + ".letra", entrada.cancion().getLetra());
            datos.setProperty(i + ".auto", Boolean.toString(entrada.automatico()));
        }
        Files.createDirectories(archivo.getParent());
        Path temporal = Files.createTempFile(archivo.getParent(), "letras", ".tmp");
        try {
            try (Writer escritor = Files.newBufferedWriter(temporal)) {
                datos.store(escritor, "Jikanle LyricLab");
            }
            Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporal);
        }
    }
}
