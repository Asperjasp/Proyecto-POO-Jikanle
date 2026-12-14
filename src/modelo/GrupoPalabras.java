package modelo;

/** Tanto el informe completo como una celda se pueden explorar en la misma tabla. */
public interface GrupoPalabras {
    Palabra[] getPalabras();
    int getApariciones();
}
