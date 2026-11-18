package servicio;

import java.util.Arrays;
import modelo.Token;

/** Modo didáctico explícito: el usuario proporciona palabras en forma de diccionario. */
public final class SegmentadorEspaciado extends Segmentador {
    @Override public Token[] segmentar(String texto) {
        String preparado = TextoJapones.normalizar(texto).replaceAll("[\\p{P}\\p{S}]", " ");
        String[] partes = preparado.split("(?U)\\s+");
        Token[] tokens = new Token[partes.length];
        int cantidad = 0;
        for (String parte : partes) {
            if (TextoJapones.contieneJapones(parte)) tokens[cantidad++] = new Token(parte, parte, "", "manual");
        }
        return Arrays.copyOf(tokens, cantidad);
    }
    @Override public String getDescripcion() {
        return "MANUAL: requiere palabras separadas por espacios y en forma de diccionario";
    }
}
