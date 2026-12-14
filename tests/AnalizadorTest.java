import datos.Lexico;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import modelo.*;
import servicio.*;

/** Pruebas de reglas con datos sintéticos, sin bibliotecas de testing. */
public final class AnalizadorTest {
    private static int comprobaciones;

    private static void verificar(boolean condicion, String mensaje) {
        comprobaciones++;
        if (!condicion) throw new AssertionError(mensaje);
    }

    public static void main(String[] args) throws Exception {
        Path carpeta = Files.createTempDirectory(Path.of("build"), "test-");
        Path niveles = carpeta.resolve("jlpt.tsv");
        Path frecuencias = carpeta.resolve("frequency.tsv");
        Files.writeString(niveles, "# Datos sintéticos para reglas\n歌う\tうたう\t5\n空\tそら\t5\n空\tから\t3\n猫\tねこ\t4\n", StandardCharsets.UTF_8);
        Files.writeString(frecuencias, "歌う\t100\n空\t101\n猫\t1000\nの\t1\n#\t70\n", StandardCharsets.UTF_8);
        Lexico lexico = new Lexico(niveles, frecuencias);
        verificar(lexico.buscarNivel("空", "ソラ") == 5, "Lectura distingue homógrafos");
        verificar(lexico.buscarNivel("空", "カラ") == 3, "Segunda lectura");
        verificar(lexico.buscarNivel("空", "") == 0, "Ambigüedad sin lectura no se inventa");
        verificar(lexico.buscarNivel("猫", "ネコ") == 4, "Katakana se normaliza");
        verificar(lexico.buscarNivel("猫", "マオ") == 0, "Lectura incorrecta no coincide");
        verificar(lexico.buscarRango("#") == 70, "Un símbolo no se confunde con el encabezado");
        verificar(lexico.buscarNivel("未登録", "") == 0 && lexico.buscarRango("未登録") == 0, "Desconocidos");

        Analizador analizador = new Analizador(lexico, new SegmentadorEspaciado());
        Informe informe = analizador.analizar(new Cancion("Ensayo", "歌う 歌う 空 猫 未登録。 hello!"));
        verificar(informe.getApariciones() == 5 && informe.getCantidadUnicas() == 4, "Repeticiones y texto latino");
        verificar(informe.contarApariciones(new CriterioNivel(5)) == 2, "Conteo JLPT por aparición");
        verificar(informe.contarApariciones(new CriterioNivel(0)) == 2, "Desconocido y ambiguo");
        verificar(informe.filtrar(new CriterioFrecuencia(100)).length == 1, "Top 100 límite inclusivo");
        verificar(informe.filtrar(new CriterioFrecuencia(1000)).length == 3, "Top acumulado");
        verificar(informe.filtrar(new CriterioTexto("歌")).length == 1, "Búsqueda parcial");
        verificar(informe.porcentaje(new CriterioNivel(5)) == 40.0, "Porcentaje usa todos los tokens japoneses");
        Criterio[] catalogo = {new CriterioNivel(5), new CriterioFrecuencia(100), new CriterioTexto("歌")};
        for (Criterio criterio : catalogo) verificar(informe.contarApariciones(criterio) == 2, "Despacho polimórfico");
        int unicas = 0;
        int apariciones = 0;
        for (int f = 0; f < 6; f++) {
            for (int c = 0; c < 6; c++) {
                unicas += informe.getCelda(f, c).getCantidad();
                apariciones += informe.getCelda(f, c).getApariciones();
            }
        }
        verificar(unicas == 4 && apariciones == 5, "Matriz conserva totales sin duplicar");
        verificar(informe.getCelda(0, 0).getApariciones() == 2, "Celda N5 / 1–100");
        verificar(informe.getCelda(5, 5).getCantidad() == 1, "Celda desconocida");
        int[] rangos = {0, 1, 100, 101, 1000, 1001, 5000, 5001, 10000, 10001};
        int[] columnas = {5, 0, 0, 1, 1, 2, 2, 3, 3, 4};
        for (int i = 0; i < rangos.length; i++) verificar(BandaFrecuencia.deRango(rangos[i]).ordinal() == columnas[i], "Límite " + rangos[i]);
        Informe vacio = analizador.analizar(new Cancion("Latino", "Hello, world! 123 🎶"));
        verificar(vacio.getApariciones() == 0 && vacio.porcentaje(new CriterioNivel(5)) == 0, "Sin división por cero");
        verificar(analizador.getCancionesAnalizadas() == 2 && analizador.getAparicionesAnalizadas() == 5, "Cierre acumulado");
        boolean rechazo = false;
        try { new Cancion("Vacía", "  "); } catch (IllegalArgumentException e) { rechazo = true; }
        verificar(rechazo, "Rechaza letra vacía");
        rechazo = false;
        try { new Cancion("Grande", "あ".repeat(50001)); } catch (IllegalArgumentException e) { rechazo = true; }
        verificar(rechazo, "Límite de tamaño");
        rechazo = false;
        try { informe.getCelda(6, 0); } catch (IllegalArgumentException e) { rechazo = true; }
        verificar(rechazo, "Valida coordenadas");
        Files.writeString(niveles, "歌う\tうたう\t9\n", StandardCharsets.UTF_8);
        rechazo = false;
        try { new Lexico(niveles, frecuencias); } catch (java.io.IOException e) { rechazo = true; }
        verificar(rechazo, "Rechaza datos mal formados");

        Lexico real = new Lexico(Path.of("data/jlpt.tsv"), Path.of("data/frequency.tsv"));
        verificar(real.getCantidadNiveles() == 8287, "Snapshot de grafías JLPT");
        verificar(real.getCantidadFrecuencias() == 44997, "Snapshot del corpus");
        verificar(real.buscarNivel("歌う", "うたう") == 5 && real.buscarRango("歌う") == 4671, "Lectura de datos reales");

        Palabra tiempo = new Palabra(new Token("時間", "時間", "じかん", "n"), 5, 200);
        Palabra jidai = new Palabra(new Token("時代", "時代", "じだい", "n"), 5, 1000);
        jidai.registrarAparicion();
        Palabra gakko = new Palabra(new Token("学校", "学校", "がっこう", "n"), 4, 300);
        Informe informeLeccion = new Informe(new Cancion("Ejemplo", "時間 時代 学校"),
                new Palabra[] {tiempo, jidai, gakko});
        Leccion[] lecciones = {
            new LeccionVocabulario(informeLeccion, 5),
            new LeccionKanji(informeLeccion, 5),
            new LeccionRepaso(informeLeccion, 5)
        };
        int[] esperados = {2, 3, 1};
        for (int i = 0; i < lecciones.length; i++) {
            verificar(lecciones[i].crearMaterial().length == esperados[i], "Lección polimórfica " + i);
            verificar(lecciones[i].getPalabras().length == 2, "Nivel seleccionado en la lección " + i);
            verificar(lecciones[i].getCancion() == informeLeccion.getCancion(), "La lección conserva su canción");
        }
        Kanji[] kanjis = lecciones[1].getKanjis();
        verificar(kanjis.length == 3, "Extrae kanji únicos de las palabras seleccionadas");
        verificar(kanjis[0].getSimbolo().equals("時") && kanjis[0].getPalabras().length == 2,
                "Un kanji puede relacionarse con varias palabras");
        verificar(lecciones[2].crearMaterial()[0].contains("時代"), "Repaso solo de palabras repetidas");
        verificar(new Kanji("𠀀").getSimbolo().equals("𠀀"), "Caracteres Han fuera de BMP");
        rechazo = false;
        try { new LeccionVocabulario(informeLeccion, 0); } catch (IllegalArgumentException e) { rechazo = true; }
        verificar(rechazo, "Valida nivel objetivo de lección");

        // Pruebas de regresión: búsqueda por lema y lectura japonesa
        Palabra cantar = new Palabra(
                new Token("歌った", "歌う", "うたう", "verbo"),
                5, 4671
        );
        verificar(new CriterioTexto("歌う").acepta(cantar), "Búsqueda por lema");
        verificar(new CriterioTexto("うたう").acepta(cantar), "Búsqueda por hiragana");
        verificar(new CriterioTexto("ウタウ").acepta(cantar), "Búsqueda por katakana");
        verificar(new CriterioTexto("歌った").acepta(cantar), "Búsqueda por forma observada");
        verificar(!new CriterioTexto("ねこ").acepta(cantar), "Sin falsos positivos");

        // Pruebas de romaji: las lecturas son la fuente, no el texto con kanji.
        Palabra romajiCantar = new Palabra(new Token("歌った", "歌う", "うたう", "verbo"), 5, 4671);
        verificar(new CriterioTexto("utau").acepta(romajiCantar), "Romaji: utau");
        verificar(new CriterioTexto("UTA").acepta(romajiCantar), "Romaji: mayúsculas y parcial");
        verificar(!new CriterioTexto("neko").acepta(romajiCantar), "Romaji: no falsos positivos");
        Palabra romajiMusica = new Palabra(new Token("音楽", "音楽", "おんがく", "sustantivo"), 5, 426);
        verificar(new CriterioTexto("ongaku").acepta(romajiMusica), "Romaji: ongaku");
        verificar(servicio.RomajiJapones.convertir("がっこう").equals("gakkou"), "Romaji: consonante doble");
        verificar(servicio.RomajiJapones.convertir("きょう").equals("kyou"), "Romaji: digrafo");

        Files.delete(niveles);
        Files.delete(frecuencias);
        Files.delete(carpeta);
        System.out.println("OK: " + comprobaciones + " comprobaciones del núcleo.");
    }
}
