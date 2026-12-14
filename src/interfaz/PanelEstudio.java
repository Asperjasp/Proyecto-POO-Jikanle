package interfaz;

import java.awt.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Locale;
import java.nio.file.Path;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import modelo.*;
import persistencia.ArchivoCanciones;
import persistencia.ArchivoCanciones.Entrada;
import servicio.Biblioteca;
import servicio.ExportadorLecciones;
import static interfaz.Estilo.*;

/** Vista de escritorio. Los cálculos y el historial pertenecen al servicio. */
public final class PanelEstudio extends JPanel {
    private final Biblioteca biblioteca;
    private final JTextField titulo = new JTextField();
    private final JTextArea letra = new JTextArea();
    private final JCheckBox automatico = new JCheckBox("Texto continuo con Kuromoji");
    private final JComboBox<Entrada> historial = new JComboBox<>();
    private final JLabel estado = texto("Abre un archivo o prueba el ejemplo.", 13, GRIS);
    private final JLabel total = texto("Tu análisis", 20, TINTA);
    private final JLabel sesion = texto("", 13, Color.WHITE);
    private final JTabbedPane vistas = new JTabbedPane();
    private final JTable resumen = tabla(), lista = tabla();
    private final JTextField consulta = new JTextField(10);
    private final JComboBox<Object> filtro = new JComboBox<>();
    private final JComboBox<String> nivel = new JComboBox<>(new String[]{"N5","N4","N3","N2","N1"});
    private final JTextArea lecciones = new JTextArea();
    private final PanelMatriz matriz;
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel resultados = new JPanel(tarjetas);

    public PanelEstudio(Biblioteca biblioteca) {
        super(new BorderLayout());
        this.biblioteca = biblioteca;
        matriz = new PanelMatriz(biblioteca);
        JPanel cabecera = panel(new BorderLayout(), 16);
        cabecera.setBackground(TINTA);
        cabecera.add(texto("JIKANLE    /    LyricLab", 21, Color.WHITE), BorderLayout.WEST);
        cabecera.add(sesion, BorderLayout.EAST);
        add(cabecera, BorderLayout.NORTH);
        JPanel zona = panel(new BorderLayout(18, 0), 18);
        zona.setBackground(PAPEL);
        zona.add(editor(), BorderLayout.WEST);
        zona.add(resultados());
        add(zona);
        sesion.setText("Sesión     " + biblioteca.sesion());
        actualizarHistorial();
    }

    private JPanel editor() {
        JPanel p = panel(new BorderLayout(0, 10), 16);
        p.setPreferredSize(new Dimension(305, 0));
        JPanel campos = panel(new GridLayout(0, 1, 0, 5), 0);
        campos.add(texto("Canción", 19, TINTA));
        titulo.setFont(fuente(15, false));
        titulo.setToolTipText("Título de la canción");
        campos.add(titulo);
        JPanel botones = panel(new GridLayout(1, 2, 6, 0), 0);
        JButton abrir = boton("Abrir .txt", false), ejemplo = boton("Ejemplo", false);
        abrir.addActionListener(e -> elegirArchivo());
        ejemplo.addActionListener(e -> cargarTexto(Path.of("examples/manual.txt"), false));
        botones.add(abrir);
        botones.add(ejemplo);
        campos.add(botones);
        campos.add(texto("Letra en japonés", 14, GRIS));
        p.add(campos, BorderLayout.NORTH);
        letra.setFont(fuente(19, false));
        letra.setMargin(new Insets(10, 10, 10, 10));
        letra.setLineWrap(true);
        p.add(new JScrollPane(letra));
        JPanel pie = panel(new GridLayout(0, 1, 0, 4), 0);
        automatico.setBackground(Color.WHITE);
        automatico.setFont(fuente(13, false));
        pie.add(automatico);
        JLabel pista = texto("Separa las palabras con espacios.", 13, GRIS);
        automatico.addItemListener(e -> pista.setText(automatico.isSelected()
                ? "Requiere el módulo opcional instalado." : "Separa las palabras con espacios."));
        pie.add(pista);
        JButton analizar = boton("Analizar y guardar", true);
        analizar.addActionListener(e -> analizar());
        pie.add(analizar);
        pie.add(texto("Historial local", 14, GRIS));
        JPanel recuperar = panel(new BorderLayout(6, 0), 0);
        historial.setFont(fuente(13, false));
        recuperar.add(historial);
        JButton ver = boton("Ver", false);
        ver.addActionListener(e -> restaurar());
        recuperar.add(ver, BorderLayout.EAST);
        pie.add(recuperar);
        pie.add(estado);
        p.add(pie, BorderLayout.SOUTH);
        return p;
    }

    private JPanel resultados() {
        JPanel p = panel(new BorderLayout(0, 12), 16);
        p.add(total, BorderLayout.NORTH);
        JPanel inicio = panel(new GridLayout(0, 1, 0, 8), 0);
        inicio.add(texto("¿Qué palabras se repiten en la canción?", 20, VIOLETA));
        inicio.add(texto("Pulsa «Ejemplo» y después «Analizar y guardar».", 15, GRIS));
        inicio.add(texto("Para el modo manual usa palabras en forma de diccionario.", 14, GRIS));
        JPanel bienvenida = panel(new GridBagLayout(), 0);
        bienvenida.add(inicio);
        resultados.add(bienvenida, "inicio");
        vistas.setFont(fuente(14, true));
        vistas.setBackground(LILA);
        vistas.setForeground(TINTA);
        JPanel cifras = panel(new BorderLayout(0, 8), 12);
        cifras.add(desplazable(resumen));
        cifras.add(texto("Los top son acumulados. El porcentaje usa todas las apariciones.", 13, GRIS), BorderLayout.SOUTH);
        vistas.addTab(" Resumen ", cifras);
        JPanel vocabulario = panel(new BorderLayout(0, 10), 12);
        JPanel busqueda = panel(new BorderLayout(8, 0), 0);
        filtro.addItem("Todas las palabras");
        for (Criterio c : biblioteca.criterios()) filtro.addItem(c);
        filtro.setFont(fuente(13, false));
        filtro.addActionListener(e -> filtrar());
        consulta.setFont(fuente(15, false));
        consulta.setToolTipText("Parte del lema, lectura o primera forma");
        consulta.addActionListener(e -> filtrar());
        JButton buscar = boton("Buscar", true);
        buscar.addActionListener(e -> filtrar());
        busqueda.add(filtro, BorderLayout.WEST);
        busqueda.add(consulta);
        busqueda.add(buscar, BorderLayout.EAST);
        vocabulario.add(busqueda, BorderLayout.NORTH);
        vocabulario.add(desplazable(lista));
        vocabulario.add(texto("Busca por lema, lectura o primera forma. Borra el texto y pulsa Buscar para volver.", 12, GRIS), BorderLayout.SOUTH);
        vistas.addTab(" Vocabulario ", vocabulario);
        vistas.addTab(" Cuadrícula ", matriz);
        JPanel practica = panel(new BorderLayout(0, 10), 12);
        JPanel opciones = panel(new FlowLayout(FlowLayout.LEFT), 0);
        opciones.add(texto("Nivel de las palabras", 15, TINTA));
        opciones.add(nivel);
        nivel.addActionListener(e -> mostrarLecciones());
        JButton exportarTxt = boton("Exportar TXT", false);
        JButton exportarCsv = boton("Exportar CSV", false);
        exportarTxt.addActionListener(e -> exportarLeccion(false));
        exportarCsv.addActionListener(e -> exportarLeccion(true));
        opciones.add(exportarTxt);
        opciones.add(exportarCsv);
        practica.add(opciones, BorderLayout.NORTH);
        lecciones.setEditable(false);
        lecciones.setLineWrap(true);
        lecciones.setWrapStyleWord(true);
        lecciones.setForeground(TINTA);
        lecciones.setMargin(new Insets(12, 12, 12, 12));
        lecciones.setFont(fuente(16, false));
        practica.add(new JScrollPane(lecciones));
        practica.add(texto("El nivel corresponde al vocabulario. Cada kanji se muestra dentro de su palabra.", 12, GRIS), BorderLayout.SOUTH);
        vistas.addTab(" Lecciones ", practica);
        resultados.add(vistas, "informe");
        p.add(resultados);
        p.add(texto("JLPT estimado con OpenJLPT    /    Frecuencia de palabras del corpus Leeds", 12, GRIS), BorderLayout.SOUTH);
        return p;
    }

    private void elegirArchivo() {
        JFileChooser selector = new JFileChooser("examples");
        if (selector.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
            cargarTexto(selector.getSelectedFile().toPath(), automatico.isSelected());
    }

    private void cargarTexto(Path ruta, boolean auto) {
        try {
            rellenar(ArchivoCanciones.leerTexto(ruta), auto);
            estado.setText("Texto listo para analizar.");
        } catch (IOException | IllegalArgumentException e) { error(e); }
    }

    private void rellenar(Cancion cancion, boolean auto) {
        titulo.setText(cancion.getTitulo());
        letra.setText(cancion.getLetra());
        letra.setCaretPosition(0);
        automatico.setSelected(auto);
    }

    private void actualizarHistorial() {
        historial.setModel(new DefaultComboBoxModel<>(biblioteca.historial().toArray(new Entrada[0])));
    }

    public void restaurar() {
        Entrada entrada = (Entrada) historial.getSelectedItem();
        if (entrada == null) return;
        rellenar(entrada.cancion(), entrada.automatico());
        try {
            biblioteca.abrir(entrada);
            mostrar("Recuperado del historial.");
        } catch (IOException | IllegalArgumentException | IllegalStateException e) { error(e); }
    }

    private void analizar() {
        try {
            biblioteca.analizar(titulo.getText(), letra.getText(), automatico.isSelected());
            actualizarHistorial();
            mostrar("Guardado en este equipo.");
        } catch (IOException | IllegalArgumentException | IllegalStateException e) { error(e); }
    }

    private void mostrar(String mensaje) {
        total.setText(biblioteca.actual().toString());
        sesion.setText("Sesión     " + biblioteca.sesion());
        datos(resumen, biblioteca.resumen(), "Criterio", "Únicas", "Apariciones", "% del total");
        resumen.getColumnModel().getColumn(0).setPreferredWidth(218);
        consulta.setText("");
        filtro.setSelectedIndex(0);
        matriz.actualizar();
        mostrarLecciones();
        vistas.setSelectedIndex(0);
        tarjetas.show(resultados, "informe");
        estado.setText(mensaje);
    }

    private void filtrar() {
        Criterio c = filtro.getSelectedIndex() == 0 ? null : (Criterio) filtro.getSelectedItem();
        palabras(lista, biblioteca.buscar(biblioteca.actual(), c, consulta.getText()));
    }

    /** Exporta el nivel seleccionado sin alterar el historial ni el informe. */
    private void exportarLeccion(boolean csv) {
        if (biblioteca.actual() == null) {
            JOptionPane.showMessageDialog(this, "Analiza una canción antes de exportar.");
            return;
        }
        int n = Integer.parseInt(nivel.getSelectedItem().toString().substring(1));
        String extension = csv ? ".csv" : ".txt";
        JFileChooser selector = new JFileChooser();
        selector.setSelectedFile(new java.io.File("LyricLab_Leccion_N" + n + extension));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        Path destino = selector.getSelectedFile().toPath();
        if (!destino.toString().toLowerCase(Locale.ROOT).endsWith(extension)) {
            destino = Path.of(destino.toString() + extension);
        }
        if (Files.exists(destino) && JOptionPane.showConfirmDialog(this,
                "El archivo ya existe. ¿Quieres reemplazarlo?", "Confirmar exportación",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            String contenido = csv
                    ? ExportadorLecciones.csv(biblioteca.buscar(
                            biblioteca.actual(), new CriterioNivel(n), ""))
                    : ExportadorLecciones.texto(
                            biblioteca.actual().getCancion().getTitulo(), "N" + n,
                            biblioteca.material(n));
            Files.writeString(destino, contenido, StandardCharsets.UTF_8);
            JOptionPane.showMessageDialog(this, "Lección exportada a:\n" + destino.toAbsolutePath());
        } catch (IOException e) {
            error(e);
        }
    }

    private void mostrarLecciones() {
        lecciones.setText(biblioteca.material(Integer.parseInt(nivel.getSelectedItem().toString().substring(1))));
        lecciones.setCaretPosition(0);
    }

    private void error(Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "Revisa la entrada", JOptionPane.WARNING_MESSAGE);
    }
}
