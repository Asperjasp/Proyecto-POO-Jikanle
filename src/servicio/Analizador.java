package servicio;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import datos.Lexico;
import modelo.Cancion;
import modelo.Informe;
import modelo.Palabra;
import modelo.Token;

public final class Analizador {
    private final Lexico lexico;
    private final Segmentador segmentador;
    private int cancionesAnalizadas;
    private int aparicionesAnalizadas;

    public Analizador(Lexico lexico, Segmentador segmentador) {
        this.lexico = lexico;
        this.segmentador = segmentador;
    }

    public Informe analizar(Cancion cancion) throws IOException {
        Token[] tokens = segmentador.segmentar(cancion.getLetra());
        // La lista conserva el orden de aparición y el índice evita recorrerla por cada token.
        ArrayList<Palabra> palabras = new ArrayList<>();
        HashMap<Clave, Palabra> indice = new HashMap<>();
        for (Token original : tokens) {
            if (!TextoJapones.contieneJapones(original.getSuperficie())) continue;
            Token token = new Token(original.getSuperficie(), TextoJapones.normalizar(original.getLema()),
                    TextoJapones.hiragana(original.getLectura()), original.getCategoria());
            Clave clave = new Clave(token.getLema(), token.getLectura());
            Palabra existente = indice.get(clave);
            if (existente != null) {
                existente.registrarAparicion();
            } else {
                Palabra nueva = new Palabra(token, lexico.buscarNivel(token.getLema(), token.getLectura()),
                        lexico.buscarRango(token.getLema()));
                palabras.add(nueva);
                indice.put(clave, nueva);
            }
        }
        Informe informe = new Informe(cancion, palabras.toArray(new Palabra[0]));
        cancionesAnalizadas++;
        aparicionesAnalizadas += informe.getApariciones();
        return informe;
    }

    private record Clave(String lema, String lectura) {}

    public int getCancionesAnalizadas() { return cancionesAnalizadas; }
    public int getAparicionesAnalizadas() { return aparicionesAnalizadas; }
    public String getModo() { return segmentador.getDescripcion(); }
    @Override public String toString() {
        return cancionesAnalizadas + " análisis · " + aparicionesAnalizadas + " apariciones japonesas";
    }
}
