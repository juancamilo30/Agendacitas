package vista;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.Component;

public class MenuPrincipal extends JFrame {

    private static final Color COLOR_LATERAL = new Color(33, 47, 61);
    private static final Color COLOR_BOTON = new Color(52, 73, 94);
    private static final Color COLOR_BOTON_HOVER = new Color(41, 128, 185);

    // Guardamos las ventanas abiertas para no abrir dos iguales
    private PersonaForm ventanaPersonas;
    private CitaForm ventanaCitas;

    public MenuPrincipal() {
        setTitle("Agenda de Citas - Panel Administrativo");
        setSize(900, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLayout(new BorderLayout());

        // Si cierran con la X, se comporta igual que el botón Salir
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                salir();
            }
        });

        add(crearBarraLateral(), BorderLayout.WEST);
        add(crearPanelBienvenida(), BorderLayout.CENTER);
    }

    // ---------- Barra lateral (logo + botones) ----------
    private JPanel crearBarraLateral() {
        JPanel lateral = new JPanel();
        lateral.setLayout(new BoxLayout(lateral, BoxLayout.Y_AXIS));
        lateral.setBackground(COLOR_LATERAL);
        lateral.setPreferredSize(new Dimension(220, 0));
        lateral.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        LogoPanel logo = new LogoPanel();
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        lateral.add(logo);

        JLabel nombre = new JLabel("AgendaCitas");
        nombre.setFont(new Font("Segoe UI", Font.BOLD, 20));
        nombre.setForeground(Color.WHITE);
        nombre.setAlignmentX(Component.CENTER_ALIGNMENT);
        lateral.add(nombre);
        lateral.add(javax.swing.Box.createVerticalStrut(30));

        JButton btnPersonas = crearBoton("Personas");
        JButton btnCitas = crearBoton("Citas");
        JButton btnSalir = crearBoton("Salir");

        btnPersonas.addActionListener(e -> abrirPersonas());
        btnCitas.addActionListener(e -> abrirCitas());
        btnSalir.addActionListener(e -> salir());

        lateral.add(btnPersonas);
        lateral.add(javax.swing.Box.createVerticalStrut(10));
        lateral.add(btnCitas);
        lateral.add(javax.swing.Box.createVerticalStrut(10));
        lateral.add(btnSalir);
        return lateral;
    }

    private JButton crearBoton(String texto) {
        JButton b = new JButton(texto);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        b.setForeground(Color.WHITE);
        b.setBackground(COLOR_BOTON);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setMaximumSize(new Dimension(190, 42));
        b.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        // Efecto al pasar el mouse
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                b.setBackground(COLOR_BOTON_HOVER);
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                b.setBackground(COLOR_BOTON);
            }
        });
        return b;
    }

    // ---------- Panel central (con animación) ----------
    private JPanel crearPanelBienvenida() {
        return new FondoAnimado();
    }

    // ---------- Acciones ----------
    private void abrirPersonas() {
        if (ventanaPersonas == null || !ventanaPersonas.isDisplayable()) {
            ventanaPersonas = new PersonaForm();
        }
        ventanaPersonas.setVisible(true);
        ventanaPersonas.toFront();
    }

    private void abrirCitas() {
        if (ventanaCitas == null || !ventanaCitas.isDisplayable()) {
            ventanaCitas = new CitaForm();
        }
        ventanaCitas.recargarPersonas();   // por si se agregaron personas nuevas
        ventanaCitas.setVisible(true);
        ventanaCitas.toFront();
    }

    private void salir() {
        JOptionPane.showMessageDialog(this,
                "Sesión cerrada correctamente.\n¡Hasta pronto!",
                "Cerrar sesión", JOptionPane.INFORMATION_MESSAGE);
        System.exit(0);
    }

    // ---------- Logo dibujado con código (un calendario) ----------
    private static class LogoPanel extends JPanel {

        LogoPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(90, 90));
            setMaximumSize(new Dimension(90, 90));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            // Cuerpo del calendario
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(10, 15, 70, 65, 14, 14);
            // Cabecera
            g2.setColor(COLOR_BOTON_HOVER);
            g2.fillRoundRect(10, 15, 70, 20, 14, 14);
            g2.fillRect(10, 25, 70, 10);
            // Argollas
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(4f));
            g2.drawLine(28, 8, 28, 20);
            g2.drawLine(62, 8, 62, 20);
            // Visto de "cita confirmada"
            g2.setColor(new Color(39, 174, 96));
            g2.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND));
            g2.drawLine(30, 58, 41, 68);
            g2.drawLine(41, 68, 60, 46);
            g2.dispose();
        }
    }
}