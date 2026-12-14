package servicio;

import java.io.IOException;
import modelo.Token;

public abstract class Segmentador {
    public static Segmentador automatico() {
        try {
            return (Segmentador) Class.forName("integracion.SegmentadorKuromoji").getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException | LinkageError e) {
            throw new IllegalStateException("Kuromoji no está instalado. Usa texto separado o instala las bibliotecas según el README.", e);
        }
    }
    public abstract Token[] segmentar(String texto) throws IOException;
    public abstract String getDescripcion();
    @Override public String toString() { return getDescripcion(); }
}
