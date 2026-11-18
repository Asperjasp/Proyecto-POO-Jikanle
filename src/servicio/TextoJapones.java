package servicio;

import java.text.Normalizer;

public final class TextoJapones {
    private TextoJapones() { }

    public static String normalizar(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFKC);
    }

    public static String hiragana(String texto) {
        String normalizado = normalizar(texto);
        StringBuilder resultado = new StringBuilder();
        for (int i = 0; i < normalizado.length(); i++) {
            char c = normalizado.charAt(i);
            resultado.append(c >= '\u30a1' && c <= '\u30f6' ? (char) (c - 0x60) : c);
        }
        return resultado.toString();
    }

    public static boolean contieneJapones(String texto) {
        for (int i = 0; i < texto.length();) {
            int cp = texto.codePointAt(i);
            Character.UnicodeScript script = Character.UnicodeScript.of(cp);
            if (script == Character.UnicodeScript.HAN || script == Character.UnicodeScript.HIRAGANA
                    || script == Character.UnicodeScript.KATAKANA) return true;
            i += Character.charCount(cp);
        }
        return false;
    }
}
