package servicio;

import java.io.IOException;
import java.util.Arrays;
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
        Palabra[] palabras = new Palabra[tokens.length];
        int cantidad = 0;
        for (Token original : tokens) {
            if (!TextoJapones.contieneJapones(original.getSuperficie())) continue;
            Token token = new Token(original.getSuperficie(), TextoJapones.normalizar(original.getLema()),
                    TextoJapones.hiragana(original.getLectura()), original.getCategoria());
            Palabra existente = null;
            for (int i = 0; i < cantidad && existente == null; i++) {
                if (palabras[i].corresponde(token)) existente = palabras[i];
            }
            if (existente != null) {
                existente.registrarAparicion();
            } else {
                palabras[cantidad++] = new Palabra(token, lexico.buscarNivel(token.getLema(), token.getLectura()),
                        lexico.buscarRango(token.getLema()));
            }
        }
        Informe informe = new Informe(cancion, Arrays.copyOf(palabras, cantidad));
        cancionesAnalizadas++;
        aparicionesAnalizadas += informe.getApariciones();
        return informe;
    }

    public int getCancionesAnalizadas() { return cancionesAnalizadas; }
    public int getAparicionesAnalizadas() { return aparicionesAnalizadas; }
    public String getModo() { return segmentador.getDescripcion(); }
    @Override public String toString() {
        return cancionesAnalizadas + " análisis · " + aparicionesAnalizadas + " apariciones japonesas";
    }
}
