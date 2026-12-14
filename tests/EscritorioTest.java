import datos.Lexico;
import excepciones.LetraInvalidaException;
import interfaz.PanelEstudio;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.ArrayList;
import javax.imageio.ImageIO;
import javax.swing.*;
import modelo.*;
import servicio.Biblioteca;

/** Activa los mismos botones del escritorio. No requiere servidor de pantalla. */
public class EscritorioTest {
    private static <T> ArrayList<T> componentes(Container raiz, Class<T> tipo) {
        ArrayList<T> encontrados = new ArrayList<>();
        for (Component hijo : raiz.getComponents()) {
            if (tipo.isInstance(hijo)) encontrados.add(tipo.cast(hijo));
            if (hijo instanceof Container c) encontrados.addAll(componentes(c, tipo));
        }
        return encontrados;
    }

    private static void clic(Container raiz, String texto) {
        componentes(raiz, JButton.class).stream().filter(b -> texto.equals(b.getText()))
                .findFirst().orElseThrow().doClick(0);
    }

    private static void distribuir(Container c) {
        c.doLayout();
        for (Component hijo : c.getComponents()) if (hijo instanceof Container p) distribuir(p);
    }

    private static void captura(PanelEstudio panel, String nombre) throws Exception {
        panel.setSize(1150, 706);
        distribuir(panel);
        BufferedImage imagen = new BufferedImage(1150, 706, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = imagen.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        panel.printAll(g);
        g.dispose();
        ImageIO.write(imagen, "png", Path.of("build", nombre + ".png").toFile());
    }

    private static void verificar(boolean condicion, String caso) {
        if (!condicion) throw new AssertionError(caso);
    }

    private static void probar(Lexico lexico, Path archivo) throws Exception {
        Biblioteca b = new Biblioteca(lexico, archivo);
        PanelEstudio panel = new PanelEstudio(b);
        panel.restaurar();
        clic(panel, "Ejemplo");
        clic(panel, "Analizar y guardar");
        verificar(b.actual().getCantidadUnicas() == 7 && b.actual().getApariciones() == 9, "Totales");
        JTabbedPane tabs = componentes(panel, JTabbedPane.class).get(0);
        captura(panel, "resumen");
        tabs.setSelectedIndex(1);
        Container vocab = (Container) tabs.getSelectedComponent();
        JTable tabla = componentes(vocab, JTable.class).get(0);
        verificar(tabla.getRowCount() == 7, "Vocabulario inicial");
        captura(panel, "vocabulario");
        componentes(vocab, JTextField.class).get(0).setText("歌");
        clic(vocab, "Buscar");
        verificar(tabla.getRowCount() == 1 && tabla.getValueAt(0, 0).equals("歌う"), "Búsqueda parcial");
        componentes(vocab, JComboBox.class).get(0).setSelectedIndex(2);
        verificar(tabla.getRowCount() == 0, "N4 excluye el verbo N5");
        tabs.setSelectedIndex(2);
        Container mapa = (Container) tabs.getSelectedComponent();
        componentes(mapa, JButton.class).get(2).doClick(0);
        JTable detalle = componentes(mapa, JTable.class).get(0);
        verificar(detalle.getRowCount() == 1 && detalle.getValueAt(0, 4).equals(2), "Celda N5");
        captura(panel, "matriz");
        tabs.setSelectedIndex(3);
        Container lecciones = (Container) tabs.getSelectedComponent();
        JTextArea texto = componentes(lecciones, JTextArea.class).get(0);
        verificar(texto.getText().contains("歌 → 歌う") && texto.getText().contains("歌う · 2 veces"), "Lecciones");
        captura(panel, "lecciones");
        componentes(lecciones, JComboBox.class).get(0).setSelectedIndex(4);
        verificar(texto.getText().contains("Sin ejemplos"), "Nivel sin coincidencias");
        try {
            b.analizar("Vacía", "", false);
            throw new AssertionError("Aceptó letra vacía");
        } catch (LetraInvalidaException esperado) { /* entrada rechazada */ }
        b.analizar("Otra", "夢\n歌う 歌う", false);
        Biblioteca reinicio = new Biblioteca(lexico, archivo);
        PanelEstudio nuevo = new PanelEstudio(reinicio);
        nuevo.restaurar();
        verificar(reinicio.historial().size() == 2 && reinicio.actual().getApariciones() == 3
                && reinicio.actual().getCancion().getLetra().equals("夢\n歌う 歌う"), "Reapertura UTF-8");
        componentes(nuevo, JComboBox.class).get(0).setSelectedIndex(1);
        clic(nuevo, "Ver");
        verificar(reinicio.actual().getApariciones() == 9, "Recuperar primera canción");
        clic(nuevo, "Analizar y guardar");
        verificar(reinicio.historial().size() == 2, "No duplicar entradas idénticas");
    }

    public static void main(String[] args) throws Exception {
        Lexico lexico = new Lexico(Path.of("data/jlpt.tsv"), Path.of("data/frequency.tsv"));
        Path carpeta = Files.createTempDirectory("lyriclab-test");
        Path archivo = carpeta.resolve("historial.properties");
        try {
            SwingUtilities.invokeAndWait(() -> {
                try { probar(lexico, archivo); }
                catch (Exception e) { throw new RuntimeException(e); }
            });
            System.out.println("OK: paneles Swing, filtros, matriz, lecciones, historial y reapertura.");
        } finally {
            Files.deleteIfExists(archivo);
            Files.deleteIfExists(carpeta);
        }
    }
}
