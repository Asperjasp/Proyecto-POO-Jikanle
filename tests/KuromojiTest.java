import datos.Lexico;
import integracion.SegmentadorKuromoji;
import java.nio.file.Path;
import modelo.*;
import servicio.Analizador;

/** Solo se ejecuta cuando están disponibles los JAR reales. */
public final class KuromojiTest {
    public static void main(String[] args) throws Exception {
        Lexico lexico = new Lexico(Path.of("data/jlpt.tsv"), Path.of("data/frequency.tsv"));
        Analizador analizador = new Analizador(lexico, new SegmentadorKuromoji());
        Informe informe = analizador.analizar(new Cancion("Prueba", "歌った。歌う。🎵 Hello!"));
        Palabra[] palabras = informe.filtrar(new CriterioTexto("歌う"));
        if (palabras.length != 1 || palabras[0].getApariciones() != 2 || palabras[0].getNivel() != 5) {
            throw new AssertionError("Las conjugaciones deben agruparse bajo 歌う / うたう / N5.");
        }
        System.out.println("OK: segmentación y lematización con Kuromoji real.");
    }
}
