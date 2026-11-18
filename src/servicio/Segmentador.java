package servicio;

import java.io.IOException;
import modelo.Token;

public abstract class Segmentador {
    public abstract Token[] segmentar(String texto) throws IOException;
    public abstract String getDescripcion();
    @Override public String toString() { return getDescripcion(); }
}
