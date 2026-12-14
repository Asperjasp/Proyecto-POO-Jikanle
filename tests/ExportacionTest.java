import modelo.Palabra;
import modelo.Token;
import servicio.ExportadorLecciones;

public final class ExportacionTest {
    public static void main(String[] args) {
        Palabra cantar = new Palabra(new Token("歌った", "歌う", "うたう", "verbo"), 5, 4671);
        cantar.registrarAparicion();
        String csv = ExportadorLecciones.csv(new Palabra[] { cantar });
        if (!csv.contains("\"歌う\",\"うたう\",\"N5\",4671,2,\"歌った\""))
            throw new AssertionError("CSV debe conservar lectura, JLPT, rango y apariciones");
        String txt = ExportadorLecciones.texto("Prueba", "N5", "歌う [うたう]");
        if (!txt.contains("Canción: Prueba") || !txt.contains("歌う [うたう]"))
            throw new AssertionError("TXT debe incluir título y contenido");
        System.out.println("OK: exportación TXT y CSV de lecciones.");
    }
}
