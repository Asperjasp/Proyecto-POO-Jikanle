package app;

import datos.Lexico;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;
import modelo.*;
import servicio.Analizador;
import servicio.Segmentador;
import servicio.SegmentadorEspaciado;

/** Entrada/salida solamente; el análisis y los filtros viven fuera del menú. */
public final class Main {
    private final Scanner entrada;
    private final Analizador analizador;
    private Informe informe;
    private final Criterio[] catalogo = {
        new CriterioNivel(5), new CriterioNivel(4), new CriterioNivel(3),
        new CriterioNivel(2), new CriterioNivel(1), new CriterioNivel(0),
        new CriterioFrecuencia(100), new CriterioFrecuencia(1000),
        new CriterioFrecuencia(5000), new CriterioFrecuencia(10000), new CriterioTexto("君")
    };

    public Main(Scanner entrada, Analizador analizador) {
        this.entrada = entrada;
        this.analizador = analizador;
    }

    public static void main(String[] args) {
        boolean manual = false;
        Path archivo = null;
        try {
            for (int i = 0; i < args.length; i++) {
                switch (args[i]) {
                    case "--segmented": manual = true; break;
                    case "--file":
                        if (++i == args.length) throw new IllegalArgumentException("Falta la ruta de --file.");
                        archivo = Path.of(args[i]);
                        break;
                    case "--help":
                        System.out.println("bash run.sh [--segmented] [--file archivo.txt]\n"
                                + "Sin argumentos: menú interactivo. --segmented: palabras ya separadas y lematizadas.");
                        return;
                    default: throw new IllegalArgumentException("Argumento desconocido: " + args[i]);
                }
            }
            Segmentador segmentador = manual ? new SegmentadorEspaciado() : cargarAutomatico();
            Lexico lexico = new Lexico(Path.of("data/jlpt.tsv"), Path.of("data/frequency.tsv"));
            Analizador analizador = new Analizador(lexico, segmentador);
            System.out.println("Jikanle · LyricLab — prototipo de consola\n" + lexico + "\n" + analizador.getModo());
            System.out.println("JLPT estimado; frecuencia del corpus Leeds. No es una calificación oficial de dificultad.");
            try (Scanner entrada = new Scanner(System.in, StandardCharsets.UTF_8)) {
                Main app = new Main(entrada, analizador);
                if (archivo != null) {
                    app.analizarArchivo(archivo);
                    app.mostrarPalabras(app.informe.getPalabras());
                } else app.menu();
            }
        } catch (IOException | IllegalArgumentException | IllegalStateException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    private static Segmentador cargarAutomatico() {
        try {
            return (Segmentador) Class.forName("integracion.SegmentadorKuromoji").getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException | LinkageError e) {
            throw new IllegalStateException("Falta Kuromoji. Ejecuta: bash scripts/setup.sh\n"
                    + "Para texto ya separado, usa: bash run.sh --segmented", e);
        }
    }

    private void menu() {
        boolean continuar = true;
        while (continuar) {
            System.out.println("\n1. Pegar letra\n2. Leer archivo UTF-8\n3. Resumen\n"
                    + "4. Catálogo de filtros\n5. Cuadrícula y consulta de celda\n6. Todas las palabras"
                    + "\n7. Vista previa de lecciones\n0. Salir");
            try {
                switch (numero("Opción: ")) {
                    case 1: pegarLetra(); break;
                    case 2:
                        String ruta = linea("Ruta: ");
                        if (ruta == null) { continuar = false; break; }
                        analizarArchivo(Path.of(ruta));
                        break;
                    case 3: exigirInforme(); resumen(); break;
                    case 4: exigirInforme(); filtros(); break;
                    case 5: exigirInforme(); cuadricula(); break;
                    case 6: exigirInforme(); mostrarPalabras(informe.getPalabras()); break;
                    case 7: exigirInforme(); lecciones(); break;
                    case 0: case -1: continuar = false; break;
                    default: System.out.println("Opción inválida.");
                }
            } catch (IOException | IllegalArgumentException | IllegalStateException e) {
                System.out.println("No se pudo completar: " + e.getMessage());
            }
        }
        System.out.println("Cierre de sesión: " + analizador);
    }

    private void pegarLetra() throws IOException {
        String titulo = linea("Título: ");
        if (titulo == null) return;
        System.out.println("Pega la letra. Termina con una línea que contenga solo FIN.");
        StringBuilder letra = new StringBuilder();
        while (entrada.hasNextLine()) {
            String linea = entrada.nextLine();
            if (linea.equals("FIN")) break;
            letra.append(linea).append('\n');
            if (letra.length() > Cancion.MAX_CARACTERES) {
                // Consumir el bloque restante evita interpretarlo como opciones de menú.
                while (entrada.hasNextLine() && !entrada.nextLine().equals("FIN")) { }
                throw new IllegalArgumentException("Máximo 50.000 caracteres por canción.");
            }
        }
        informe = analizador.analizar(new Cancion(titulo, letra.toString()));
        resumen();
    }

    private void analizarArchivo(Path archivo) throws IOException {
        if (Files.size(archivo) > 300_000) throw new IllegalArgumentException("Archivo demasiado grande para una letra.");
        String letra = Files.readString(archivo, StandardCharsets.UTF_8);
        informe = analizador.analizar(new Cancion(archivo.getFileName().toString(), letra));
        resumen();
    }

    private void exigirInforme() {
        if (informe == null) throw new IllegalStateException("Primero analiza una letra.");
    }

    private void resumen() {
        System.out.println("\n" + informe);
        System.out.println("Se cuentan tokens japoneses, incluidas partículas y auxiliares; se omiten símbolos y texto latino.");
        System.out.printf("%-29s %8s %12s %9s%n", "Criterio", "Únicas", "Apariciones", "% total");
        for (int i = 0; i < 10; i++) {
            Criterio criterio = catalogo[i];
            System.out.printf("%-29s %8d %12d %8.1f%%%n", criterio.getNombre(),
                    informe.filtrar(criterio).length, informe.contarApariciones(criterio), informe.porcentaje(criterio));
        }
        System.out.println("Los top son acumulados: top 1.000 incluye top 100. No se suman entre sí.");
    }

    private void filtros() {
        for (int i = 0; i < catalogo.length; i++) {
            // Mismo arreglo, misma llamada, tres implementaciones; no se pregunta por el tipo.
            System.out.printf("%2d. %s (%d únicas)%n", i + 1, catalogo[i], informe.filtrar(catalogo[i]).length);
        }
        int seleccion = numero("Filtro (0 vuelve; 11 permite cambiar la búsqueda): ");
        if (seleccion == 0 || seleccion == -1) return;
        if (seleccion < 1 || seleccion > catalogo.length) throw new IllegalArgumentException("Filtro inválido.");
        if (seleccion == 11) {
            String texto = linea("Parte de la palabra o lectura: ");
            if (texto == null) return;
            catalogo[10] = new CriterioTexto(texto);
        }
        mostrarPalabras(informe.filtrar(catalogo[seleccion - 1]));
    }

    private void cuadricula() {
        BandaFrecuencia[] bandas = BandaFrecuencia.values();
        for (int c = 0; c < bandas.length; c++) System.out.println("Columna " + (c + 1) + ": " + bandas[c]);
        System.out.println("Cada celda muestra palabras únicas. Intervalos excluyentes.");
        System.out.printf("%-13s", "Fila / nivel");
        for (int c = 1; c <= 6; c++) System.out.printf("[%5d] ", c);
        System.out.println();
        for (int f = 0; f < 6; f++) {
            System.out.printf("%-13s", (f + 1) + " / " + (f == 5 ? "Sin JLPT" : "N" + (5 - f)));
            for (int c = 0; c < 6; c++) System.out.printf("[%5d] ", informe.getCelda(f, c).getCantidad());
            System.out.println();
        }
        int fila = numero("Consultar fila (0 vuelve): ");
        if (fila == 0 || fila == -1) return;
        int columna = numero("Columna: ");
        if (columna == -1) return;
        Celda celda = informe.getCelda(fila - 1, columna - 1);
        System.out.println(celda);
        mostrarPalabras(celda.getPalabras());
    }

    private void mostrarPalabras(Palabra[] palabras) {
        if (palabras.length == 0) { System.out.println("Sin coincidencias."); return; }
        // Tabuladores: el ancho visible de los caracteres japoneses depende del terminal.
        System.out.println("Lema\tLectura\tJLPT\tRango\tVeces\tPrimera forma");
        for (Palabra palabra : palabras) {
            System.out.printf("%s\t%s\t%s\t%s\t%d\t%s%n", palabra.getLema(),
                    palabra.getLectura().isBlank() ? "?" : palabra.getLectura(),
                    palabra.getEtiquetaNivel(), palabra.getRango() == 0 ? "?" : palabra.getRango(),
                    palabra.getApariciones(), palabra.getEjemplo());
        }
    }

    private void lecciones() {
        int nivel = numero("Nivel objetivo N1–N5 (0 vuelve): ");
        if (nivel == 0 || nivel == -1) return;
        // La selección y elaboración del material vive en modelo, no en el menú.
        Leccion[] catalogo = {
            new LeccionVocabulario(informe, nivel),
            new LeccionKanji(informe, nivel),
            new LeccionRepaso(informe, nivel)
        };
        for (Leccion leccion : catalogo) {
            System.out.println("\n" + leccion);
            String[] material = leccion.crearMaterial();
            if (material.length == 0) System.out.println("Sin material para este nivel en la canción.");
            for (String linea : material) System.out.println("  • " + linea);
        }
        System.out.println("El nivel pertenece a las palabras seleccionadas; no clasifica cada kanji por JLPT.");
    }

    private String linea(String mensaje) {
        System.out.print(mensaje);
        return entrada.hasNextLine() ? entrada.nextLine() : null;
    }
    private int numero(String mensaje) {
        String valor = linea(mensaje);
        if (valor == null) return -1;
        try { return Integer.parseInt(valor.strip()); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Escribe un número entero."); }
    }
    @Override public String toString() { return "Consola LyricLab"; }
}
