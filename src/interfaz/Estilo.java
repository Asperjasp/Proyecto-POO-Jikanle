package interfaz;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

final class Estilo {
    static final Color TINTA = new Color(0x26183F), VIOLETA = new Color(0x6532B6),
            LILA = new Color(0xEDE6FA), PAPEL = new Color(0xF7F5FB), GRIS = new Color(0x584F70);
    private Estilo() {}

    static Font fuente(int tam, boolean negrita) {
        Font jp = new Font("Noto Sans CJK JP", negrita ? Font.BOLD : Font.PLAIN, tam);
        return jp.canDisplay('歌') ? jp : new Font("Dialog", jp.getStyle(), tam);
    }

    static JLabel texto(String contenido, int tam, Color color) {
        JLabel etiqueta = new JLabel(contenido);
        etiqueta.setFont(fuente(tam, tam >= 17));
        etiqueta.setForeground(color);
        return etiqueta;
    }

    static JButton boton(String titulo, boolean principal) {
        JButton b = new JButton(titulo);
        b.setContentAreaFilled(false);
        b.setFont(fuente(14, true));
        b.setForeground(principal ? Color.WHITE : VIOLETA);
        b.setBackground(principal ? VIOLETA : LILA);
        b.setOpaque(true);
        b.setBorder(new EmptyBorder(9, 14, 9, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    static JScrollPane desplazable(JTable tabla) {
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setColumnHeaderView(tabla.getTableHeader());
        return scroll;
    }

    static JPanel panel(LayoutManager layout, int margen) {
        JPanel p = new JPanel(layout);
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(margen, margen, margen, margen));
        return p;
    }

    static JTable tabla() {
        JTable t = new JTable(new DefaultTableModel() {
            @Override public boolean isCellEditable(int fila, int columna) { return false; }
        }) {
            @Override public Component prepareRenderer(javax.swing.table.TableCellRenderer r, int f, int c) {
                Component comp = super.prepareRenderer(r, f, c);
                if (!isRowSelected(f)) comp.setBackground(f % 2 == 0 ? Color.WHITE : PAPEL);
                return comp;
            }
        };
        t.setFont(fuente(15, false));
        t.setForeground(TINTA);
        t.setRowHeight(34);
        t.setShowGrid(false);
        t.setSelectionBackground(LILA);
        t.setSelectionForeground(TINTA);
        t.getTableHeader().setFont(fuente(13, true));
        t.getTableHeader().setPreferredSize(new Dimension(0, 34));
        t.getTableHeader().setReorderingAllowed(false);
        t.setFillsViewportHeight(true);
        return t;
    }

    static void datos(JTable tabla, Object[][] filas, String... nombres) {
        ((DefaultTableModel) tabla.getModel()).setDataVector(filas, nombres);
    }

    static void palabras(JTable tabla, modelo.Palabra[] palabras) {
        Object[][] filas = new Object[palabras.length][];
        for (int i = 0; i < palabras.length; i++) {
            modelo.Palabra p = palabras[i];
            filas[i] = new Object[] {p.getLema(), p.getLectura().isBlank() ? "—" : p.getLectura(),
                    p.getEtiquetaNivel(), p.getRango() == 0 ? "—" : p.getRango(), p.getApariciones(), p.getEjemplo()};
        }
        datos(tabla, filas, "Lema", "Lectura", "JLPT", "Rango", "Veces", "Primera forma");
    }
}
