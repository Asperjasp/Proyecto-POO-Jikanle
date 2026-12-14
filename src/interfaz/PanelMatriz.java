package interfaz;

import java.awt.*;
import javax.swing.*;
import modelo.*;
import servicio.Biblioteca;
import static interfaz.Estilo.*;

final class PanelMatriz extends JPanel {
    private final JButton[][] botones = new JButton[6][6];
    private final JTable detalle = tabla();
    private final JLabel seleccion = texto("Selecciona una celda para explorar sus palabras.", 14, GRIS);
    private final Biblioteca biblioteca;
    private JButton marcado;

    PanelMatriz(Biblioteca biblioteca) {
        super(new BorderLayout(0, 10));
        this.biblioteca = biblioteca;
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(10, 14, 14, 14));
        JPanel mapa = panel(new GridLayout(7, 7, 4, 4), 0);
        mapa.add(texto("JLPT / rango", 12, GRIS));
        for (BandaFrecuencia banda : BandaFrecuencia.values()) {
            JLabel nombre = texto(banda.toString(), 12, GRIS);
            nombre.setHorizontalAlignment(SwingConstants.CENTER);
            mapa.add(nombre);
        }
        String[] niveles = {"N5", "N4", "N3", "N2", "N1", "Sin JLPT"};
        for (int f = 0; f < 6; f++) {
            mapa.add(texto(niveles[f], 14, TINTA));
            for (int c = 0; c < 6; c++) {
                int fila = f, columna = c;
                JButton b = boton("0", false);
                b.setBorder(BorderFactory.createEmptyBorder(3, 1, 3, 1));
                b.addActionListener(e -> consultar(fila, columna, niveles[fila]));
                mapa.add(b);
                botones[f][c] = b;
            }
        }
        JPanel superior = panel(new BorderLayout(0, 8), 0);
        superior.add(texto("Palabras únicas por nivel y rango de frecuencia", 17, TINTA), BorderLayout.NORTH);
        superior.add(mapa);
        superior.add(seleccion, BorderLayout.SOUTH);
        add(superior, BorderLayout.NORTH);
        add(desplazable(detalle));
    }

    void actualizar() {
        marcado = null;
        for (int f = 0; f < 6; f++) {
            for (int c = 0; c < 6; c++) {
                JButton b = botones[f][c];
                int n = biblioteca.actual().getCelda(f, c).getCantidad();
                b.setText(Integer.toString(n));
                b.setBackground(n == 0 ? PAPEL : LILA);
                b.setForeground(n == 0 ? GRIS : VIOLETA);
            }
        }
        seleccion.setText("Selecciona una celda para explorar sus palabras.");
        palabras(detalle, new Palabra[0]);
    }

    private void consultar(int f, int c, String nivel) {
        if (marcado != null) actualizarColor();
        marcado = botones[f][c];
        marcado.setBackground(VIOLETA);
        marcado.setForeground(Color.WHITE);
        Celda celda = biblioteca.actual().getCelda(f, c);
        seleccion.setText(nivel + "   /   " + BandaFrecuencia.values()[c] + "     ·     " + celda);
        palabras(detalle, biblioteca.buscar(celda, null, ""));
    }

    private void actualizarColor() {
        boolean vacio = marcado.getText().equals("0");
        marcado.setBackground(vacio ? PAPEL : LILA);
        marcado.setForeground(vacio ? GRIS : VIOLETA);
    }
}
