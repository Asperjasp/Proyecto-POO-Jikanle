package servicio;

import java.util.HashMap;
import java.util.Map;

/** Transliteración básica a romaji ASCII para búsquedas; no altera tokens ni JLPT. */
public final class RomajiJapones {
    private static final Map<Character, String> BASE = new HashMap<>();
    private RomajiJapones() {}

    static {
        fila("あいうえお", "a i u e o");
        fila("かきくけこ", "ka ki ku ke ko");
        fila("さしすせそ", "sa shi su se so");
        fila("たちつてと", "ta chi tsu te to");
        fila("なにぬねの", "na ni nu ne no");
        fila("はひふへほ", "ha hi fu he ho");
        fila("まみむめも", "ma mi mu me mo");
        fila("やゆよ", "ya yu yo");
        fila("らりるれろ", "ra ri ru re ro");
        fila("わをん", "wa wo n");
        fila("がぎぐげご", "ga gi gu ge go");
        fila("ざじずぜぞ", "za ji zu ze zo");
        fila("だぢづでど", "da ji zu de do");
        fila("ばびぶべぼ", "ba bi bu be bo");
        fila("ぱぴぷぺぽ", "pa pi pu pe po");
        fila("ぁぃぅぇぉ", "a i u e o");
        fila("ゃゅょ", "ya yu yo");
        fila("ゔゐゑ", "vu wi we");
    }

    private static void fila(String kana, String romanizado) {
        String[] valores = romanizado.split(" ");
        if (kana.length() != valores.length) throw new IllegalStateException("Tabla de romaji incorrecta");
        for (int i = 0; i < kana.length(); i++) BASE.put(kana.charAt(i), valores[i]);
    }

    private static String silaba(char actual, char siguiente) {
        String inicio = switch (actual) {
            case 'き' -> "ky"; case 'ぎ' -> "gy";
            case 'し' -> "sh"; case 'じ', 'ぢ' -> "j";
            case 'ち' -> "ch"; case 'に' -> "ny";
            case 'ひ' -> "hy"; case 'び' -> "by"; case 'ぴ' -> "py";
            case 'み' -> "my"; case 'り' -> "ry";
            default -> null;
        };
        if (inicio == null) return null;
        String vocal = switch (siguiente) {
            case 'ゃ' -> "a"; case 'ゅ' -> "u"; case 'ょ' -> "o";
            default -> null;
        };
        return vocal == null ? null : inicio + vocal;
    }

    public static String convertir(String texto) {
        if (texto == null || texto.isEmpty()) return "";
        String kana = TextoJapones.hiragana(texto);
        StringBuilder salida = new StringBuilder();
        for (int i = 0; i < kana.length(); i++) {
            char actual = kana.charAt(i);
            if (actual == 'っ') {
                if (i + 1 < kana.length()) {
                    String siguiente = i + 2 < kana.length() ? silaba(kana.charAt(i + 1), kana.charAt(i + 2)) : null;
                    if (siguiente == null) siguiente = BASE.get(kana.charAt(i + 1));
                    if (siguiente != null && !siguiente.isEmpty()) {
                        // まっちゃ -> matcha, きって -> kitte
                        salida.append(siguiente.startsWith("ch") ? 't' : siguiente.charAt(0));
                    }
                }
                continue;
            }
            if (actual == 'ー') {
                for (int j = salida.length() - 1; j >= 0; j--) {
                    char ultimo = salida.charAt(j);
                    if ("aeiou".indexOf(ultimo) >= 0) { salida.append(ultimo); break; }
                    if (!Character.isLetter(ultimo)) break;
                }
                continue;
            }
            if (i + 1 < kana.length()) {
                String combinacion = silaba(actual, kana.charAt(i + 1));
                if (combinacion != null) { salida.append(combinacion); i++; continue; }
            }
            salida.append(BASE.getOrDefault(actual, String.valueOf(actual)));
        }
        return salida.toString().toLowerCase(java.util.Locale.ROOT);
    }
}
