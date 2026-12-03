package vista;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.Box;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Estilo visual compartido por todas las ventanas.
 * Para cambiar los colores de todo el programa, edita las constantes de abajo.
 */
public final class Estilo {

    // ---------- Paleta (la misma del menú principal) ----------
    public static final Color LATERAL = new Color(33, 47, 61);
    public static final Color AZUL = new Color(41, 128, 185);
    public static final Color VERDE = new Color(39, 174, 96);
    public static final Color ROJO = new Color(192, 57, 43);
    public static final Color NARANJA = new Color(230, 126, 34);
    public static final Color GRIS_BOTON = new Color(127, 140, 141);
    public static final Color FONDO = new Color(236, 240, 241);
    public static final Color TEXTO = new Color(44, 62, 80);
    public static final Color BORDE = new Color(205, 212, 217);
    public static final Color FILA_ALT = new Color(246, 248, 250);

    public static final Font FUENTE = new Font("Segoe UI", Font.PLAIN, 14);

    private Estilo() {
    }

    // ---------- Ajustes generales (cuadros de mensaje) ----------
    public static void aplicarGlobal() {
        UIManager.put("OptionPane.messageFont", FUENTE);
        UIManager.put("OptionPane.buttonFont", FUENTE);
        UIManager.put("OptionPane.messageForeground", TEXTO);
        UIManager.put("ToolTip.font", FUENTE);
    }

    // ---------- Estructura de ventana ----------
    // Pone fondo, encabezado y devuelve el panel donde va el contenido
    public static JPanel preparar(JFrame ventana, String titulo, String subtitulo) {
        ventana.getContentPane().setBackground(FONDO);
        ventana.setLayout(new BorderLayout());
        ventana.add(crearEncabezado(titulo, subtitulo), BorderLayout.NORTH);

        JPanel cuerpo = new JPanel(new BorderLayout(0, 14));
        cuerpo.setOpaque(false);
        cuerpo.setBorder(new EmptyBorder(16, 20, 20, 20));
        ventana.add(cuerpo, BorderLayout.CENTER);
        return cuerpo;
    }

    private static JPanel crearEncabezado(String titulo, String subtitulo) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(LATERAL);
        p.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 3, 0, AZUL),
                new EmptyBorder(16, 24, 16, 24)));

        JLabel t = new JLabel(titulo);
        t.setFont(new Font("Segoe UI", Font.BOLD, 24));
        t.setForeground(Color.WHITE);

        JLabel s = new JLabel(subtitulo);
        s.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        s.setForeground(new Color(174, 182, 191));

        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 2));
        textos.setOpaque(false);
        textos.add(t);
        textos.add(s);

        JLabel marca = new JLabel("AgendaCitas");
        marca.setFont(new Font("Segoe UI", Font.BOLD, 16));
        marca.setForeground(AZUL);

        p.add(textos, BorderLayout.WEST);
        p.add(marca, BorderLayout.EAST);
        return p;
    }

    // ---------- Tarjeta (bloque blanco con borde redondeado y sombra) ----------
    public static JPanel tarjeta(String titulo) {
        Tarjeta t = new Tarjeta(new BorderLayout(0, 12));
        JLabel l = new JLabel(titulo);
        l.setFont(new Font("Segoe UI", Font.BOLD, 16));
        l.setForeground(AZUL);
        t.add(l, BorderLayout.NORTH);
        return t;
    }

    private static class Tarjeta extends JPanel {

        Tarjeta(LayoutManager lm) {
            super(lm);
            setOpaque(false);
            setBorder(new EmptyBorder(16, 18, 20, 22));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth() - 4;
            int h = getHeight() - 4;
            g2.setColor(new Color(0, 0, 0, 18));      // sombra
            g2.fillRoundRect(3, 4, w, h, 18, 18);
            g2.setColor(Color.WHITE);                  // fondo
            g2.fillRoundRect(0, 0, w, h, 18, 18);
            g2.setColor(BORDE);                        // borde
            g2.drawRoundRect(0, 0, w - 1, h - 1, 18, 18);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ---------- Formulario: etiqueta + campo en una cuadrícula ----------
    // columna: 0 = izquierda, 1 = derecha
    public static void fila(JPanel panel, int fila, int columna, String texto, JComponent campo) {
        GridBagConstraints e = new GridBagConstraints();
        e.gridx = columna * 2;
        e.gridy = fila;
        e.anchor = GridBagConstraints.WEST;
        e.insets = new Insets(6, columna == 0 ? 0 : 28, 6, 10);
        panel.add(etiqueta(texto), e);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = columna * 2 + 1;
        c.gridy = fila;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(6, 0, 6, 0);
        panel.add(campo, c);
    }

    public static JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(TEXTO);
        return l;
    }

    // ---------- Campos de texto ----------
    public static void campo(JTextField f) {
        f.setFont(FUENTE);
        f.setForeground(TEXTO);
        f.setCaretColor(AZUL);
        f.setBackground(Color.WHITE);
        f.setBorder(bordeCampo(BORDE, 1));
        f.setPreferredSize(new Dimension(180, 38));
        f.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (f.isEditable()) {
                    f.setBorder(bordeCampo(AZUL, 2));
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                f.setBorder(bordeCampo(BORDE, 1));
            }
        });
    }

    public static void campoLectura(JTextField f) {
        campo(f);
        f.setEditable(false);
        f.setBackground(new Color(243, 245, 247));
        f.setForeground(GRIS_BOTON);
    }

    public static void combo(JComboBox<?> c) {
        c.setFont(FUENTE);
        c.setForeground(TEXTO);
        c.setBackground(Color.WHITE);
        c.setPreferredSize(new Dimension(180, 38));
    }

    private static Border bordeCampo(Color color, int grosor) {
        return new CompoundBorder(
                new BordeRedondeado(color, 10, grosor),
                new EmptyBorder(4, 10, 4, 10));
    }

    // Borde redondeado (siempre ocupa 2 px para que el campo no "salte" al enfocarse)
    private static class BordeRedondeado extends AbstractBorder {

        private final Color color;
        private final int radio;
        private final int grosor;

        BordeRedondeado(Color color, int radio, int grosor) {
            this.color = color;
            this.radio = radio;
            this.grosor = grosor;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(grosor));
            g2.drawRoundRect(x + 1, y + 1, w - 3, h - 3, radio, radio);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(2, 2, 2, 2);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(2, 2, 2, 2);
            return insets;
        }
    }

    // ---------- Botones ----------
    public static JButton boton(String texto, Color color) {
        return new BotonRedondeado(texto, color);
    }

    public static JPanel panelBotones(JButton... botones) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(10, 0, 0, 0));
        for (JButton b : botones) {
            p.add(b);
            p.add(Box.createHorizontalStrut(10));
        }
        return p;
    }

    private static class BotonRedondeado extends JButton {

        private final Color base;

        BotonRedondeado(String texto, Color base) {
            super(texto);
            this.base = base;
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9, 20, 9, 20));
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            d.height = Math.max(d.height, 40);
            return d;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            Color c = base;
            if (getModel().isPressed()) {
                c = base.darker();
            } else if (getModel().isRollover()) {
                c = mezclar(base, Color.WHITE, 0.18);
            }
            g2.setColor(c);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static Color mezclar(Color a, Color b, double f) {
        return new Color(
                (int) (a.getRed() + (b.getRed() - a.getRed()) * f),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * f),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * f));
    }

    // ---------- Tablas ----------
    public static JScrollPane tabla(JTable t) {
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setForeground(TEXTO);
        t.setRowHeight(32);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(new Color(232, 236, 239));
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionBackground(new Color(204, 228, 247));
        t.setSelectionForeground(TEXTO);
        t.setFillsViewportHeight(true);
        t.setDefaultRenderer(Object.class, new RendererFilas());

        JTableHeader h = t.getTableHeader();
        h.setDefaultRenderer(new RendererEncabezado());
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(100, 36));

        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(BORDE));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    // Pinta con color la columna de estado
    public static void columnaEstado(JTable t, int columna) {
        t.getColumnModel().getColumn(columna).setCellRenderer(new RendererEstado());
    }

    public static Color colorEstado(String estado) {
        if (estado == null) {
            return Color.WHITE;
        }
        switch (estado) {
            case "Pendiente":  return new Color(255, 243, 205);
            case "Confirmada": return new Color(209, 236, 241);
            case "Completada": return new Color(212, 237, 218);
            case "Cancelada":  return new Color(248, 215, 218);
            default:           return Color.WHITE;
        }
    }

    private static class RendererEncabezado extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v,
                boolean sel, boolean foc, int fila, int col) {
            super.getTableCellRendererComponent(t, v, false, false, fila, col);
            setOpaque(true);
            setBackground(AZUL);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setBorder(new EmptyBorder(0, 10, 0, 10));
            return this;
        }
    }

    private static class RendererFilas extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v,
                boolean sel, boolean foc, int fila, int col) {
            super.getTableCellRendererComponent(t, v, sel, false, fila, col);
            setBorder(new EmptyBorder(0, 10, 0, 10));
            setForeground(TEXTO);
            if (!sel) {
                setBackground(fila % 2 == 0 ? Color.WHITE : FILA_ALT);
            }
            return this;
        }
    }

    private static class RendererEstado extends RendererFilas {

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v,
                boolean sel, boolean foc, int fila, int col) {
            super.getTableCellRendererComponent(t, v, sel, foc, fila, col);
            if (!sel) {
                setBackground(colorEstado(v == null ? "" : v.toString()));
            }
            setFont(getFont().deriveFont(Font.BOLD));
            return this;
        }
    }
}