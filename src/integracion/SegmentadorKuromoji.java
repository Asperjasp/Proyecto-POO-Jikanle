package integracion;

import java.io.IOException;
import java.io.StringReader;
import java.util.Arrays;
import modelo.Token;
import servicio.Segmentador;
import servicio.TextoJapones;
import org.apache.lucene.analysis.ja.JapaneseTokenizer;
import org.apache.lucene.analysis.ja.tokenattributes.BaseFormAttribute;
import org.apache.lucene.analysis.ja.tokenattributes.PartOfSpeechAttribute;
import org.apache.lucene.analysis.ja.tokenattributes.ReadingAttribute;
import org.apache.lucene.analysis.tokenattributes.CharTermAttribute;

/** Lucene expone un flujo de tokens: nuestro código no utiliza List ni mapas. */
public final class SegmentadorKuromoji extends Segmentador {
    @Override public Token[] segmentar(String texto) throws IOException {
        Token[] resultado = new Token[128];
        int cantidad = 0;
        // NORMAL evita los tokens alternativos superpuestos de SEARCH (doble conteo).
        try (JapaneseTokenizer tokenizer = nuevoTokenizer(TextoJapones.normalizar(texto))) {
            CharTermAttribute termino = tokenizer.addAttribute(CharTermAttribute.class);
            BaseFormAttribute base = tokenizer.addAttribute(BaseFormAttribute.class);
            ReadingAttribute lectura = tokenizer.addAttribute(ReadingAttribute.class);
            PartOfSpeechAttribute categoria = tokenizer.addAttribute(PartOfSpeechAttribute.class);
            tokenizer.reset();
            while (tokenizer.incrementToken()) {
                String superficie = termino.toString();
                if (!TextoJapones.contieneJapones(superficie)) continue;
                String lema = base.getBaseForm();
                if (lema == null) lema = superficie;
                // La lectura de 歌った es うたった, pero su lema 歌う se agrupa con うたう.
                String kana = lema.equals(superficie) ? lectura.getReading() : lecturaDelLema(lema);
                if (cantidad == resultado.length) resultado = Arrays.copyOf(resultado, cantidad * 2);
                resultado[cantidad++] = new Token(superficie, lema, kana, categoria.getPartOfSpeech());
            }
            tokenizer.end();
        }
        return Arrays.copyOf(resultado, cantidad);
    }

    private JapaneseTokenizer nuevoTokenizer(String texto) {
        JapaneseTokenizer tokenizer = new JapaneseTokenizer(null, true, JapaneseTokenizer.Mode.NORMAL);
        tokenizer.setReader(new StringReader(texto));
        return tokenizer;
    }

    private String lecturaDelLema(String lema) throws IOException {
        try (JapaneseTokenizer tokenizer = nuevoTokenizer(lema)) {
            CharTermAttribute termino = tokenizer.addAttribute(CharTermAttribute.class);
            ReadingAttribute lectura = tokenizer.addAttribute(ReadingAttribute.class);
            tokenizer.reset();
            String resultado = "";
            int cantidad = 0;
            while (tokenizer.incrementToken()) {
                cantidad++;
                if (termino.toString().equals(lema)) resultado = lectura.getReading();
            }
            tokenizer.end();
            return cantidad == 1 ? resultado : "";
        }
    }

    @Override public String getDescripcion() { return "Kuromoji / Lucene 9.12.3 · segmentación automática"; }
}
