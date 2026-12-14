package interfaz;

import datos.Lexico;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Path;
import javax.swing.*;
import servicio.Biblioteca;

public final class VentanaPrincipal {
    private VentanaPrincipal() {}

    public static void abrir() {
        try {
            Lexico lexico = new Lexico(Path.of("data/jlpt.tsv"), Path.of("data/frequency.tsv"));
            Biblioteca biblioteca = new Biblioteca(lexico, Path.of("datos/historial.properties"));
            JFrame ventana = new JFrame("Jikanle • LyricLab");
            ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            PanelEstudio panel = new PanelEstudio(biblioteca);
            ventana.setContentPane(panel);
            Rectangle area = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            ventana.setSize(Math.min(1180, area.width), Math.min(740, area.height));
            ventana.setLocationRelativeTo(null);
            ventana.setVisible(true);
            panel.restaurar();
        } catch (IOException | RuntimeException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "No se pudo abrir LyricLab", JOptionPane.ERROR_MESSAGE);
        }
    }
}
