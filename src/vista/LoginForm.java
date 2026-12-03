package vista;

import dao.UsuarioDAO;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

public class LoginForm extends JFrame {

    private final UsuarioDAO dao = new UsuarioDAO();

    private JTextField txtUsuario;
    private JPasswordField txtClave;
    private JLabel lblMensaje;

    // Animación de sacudida al fallar
    private int sacudida = 0;
    private Timer timerSacudida;

    public LoginForm() {
        setTitle("AgendaCitas - Iniciar sesión");
        setSize(420, 540);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLayout(new BorderLayout());

        add(crearPanelLogo(), BorderLayout.NORTH);
        add(crearPanelFormulario(), BorderLayout.CENTER);
    }

    // ---------- Logo ----------
    private JPanel crearPanelLogo() {
        JPanel p = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0,
                        new Color(33, 47, 61), 0, getHeight(),
                        new Color(21, 67, 96)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(420, 170));
        p.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Logo calendario pequeño dibujado
        JPanel logo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(5, 10, 54, 48, 10, 10);
                g2.setColor(new Color(41, 128, 185));
                g2.fillRoundRect(5, 10, 54, 15, 10, 10);
                g2.fillRect(5, 18, 54, 7);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(3f));
                g2.drawLine(18, 4, 18, 14);
                g2.drawLine(46, 4, 46, 14);
                g2.setColor(new Color(39, 174, 96));
                g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND,
                        BasicStroke.JOIN_ROUND));
                g2.drawLine(18, 42, 27, 52);
                g2.drawLine(27, 52, 46, 32);
                g2.dispose();
            }
        };
        logo.setOpaque(false);
        logo.setPreferredSize(new Dimension(64, 64));

        JLabel titulo = new JLabel("AgendaCitas", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titulo.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Sistema de gestión de citas", SwingConstants.CENTER);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sub.setForeground(new Color(174, 182, 191));

        JPanel textos = new JPanel(new GridBagLayout());
        textos.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 0;
        g.insets = new Insets(0, 0, 4, 0);
        textos.add(logo, g);
        g.gridy = 1;
        textos.add(titulo, g);
        g.gridy = 2;
        textos.add(sub, g);

        p.add(textos, BorderLayout.CENTER);
        return p;
    }

    // ---------- Formulario ----------
    private JPanel crearPanelFormulario() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(new Color(236, 240, 241));
        p.setBorder(new EmptyBorder(30, 40, 30, 40));

        txtUsuario = new JTextField();
        txtClave = new JPasswordField();
        lblMensaje = new JLabel(" ", SwingConstants.CENTER);

        // Estilo de los campos
        for (javax.swing.JComponent c :
                new javax.swing.JComponent[]{txtUsuario, txtClave}) {
            c.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            c.setPreferredSize(new Dimension(300, 44));
            c.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 206, 211), 1),
                    new EmptyBorder(8, 12, 8, 12)));
            c.setBackground(Color.WHITE);
        }

        JLabel lblUser = etiqueta("Usuario");
        JLabel lblPass = etiqueta("Contraseña");

        lblMensaje.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblMensaje.setForeground(new Color(192, 57, 43));

        JButton btnEntrar = new JButton("Entrar");
        btnEntrar.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnEntrar.setForeground(Color.WHITE);
        btnEntrar.setBackground(new Color(41, 128, 185));
        btnEntrar.setFocusPainted(false);
        btnEntrar.setBorderPainted(false);
        btnEntrar.setOpaque(true);
        btnEntrar.setPreferredSize(new Dimension(300, 44));
        btnEntrar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnEntrar.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btnEntrar.setBackground(new Color(52, 152, 219));
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                btnEntrar.setBackground(new Color(41, 128, 185));
            }
        });
        btnEntrar.addActionListener((ActionEvent e) -> intentarLogin());

        // Enter en la contraseña también entra
        txtClave.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    intentarLogin();
                }
            }
        });

        JLabel lblOlvide = new JLabel("Usuario por defecto: admin / admin123",
                SwingConstants.CENTER);
        lblOlvide.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblOlvide.setForeground(new Color(127, 140, 141));

        // Layout en cuadrícula
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.gridx = 0;

        c.gridy = 0; c.insets = new Insets(0, 0, 4, 0);
        p.add(lblUser, c);
        c.gridy = 1; c.insets = new Insets(0, 0, 16, 0);
        p.add(txtUsuario, c);
        c.gridy = 2; c.insets = new Insets(0, 0, 4, 0);
        p.add(lblPass, c);
        c.gridy = 3; c.insets = new Insets(0, 0, 10, 0);
        p.add(txtClave, c);
        c.gridy = 4; c.insets = new Insets(0, 0, 10, 0);
        p.add(lblMensaje, c);
        c.gridy = 5; c.insets = new Insets(0, 0, 16, 0);
        p.add(btnEntrar, c);
        c.gridy = 6; c.insets = new Insets(0, 0, 0, 0);
        p.add(lblOlvide, c);

        return p;
    }

    private JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(new Color(44, 62, 80));
        return l;
    }

    // ---------- Lógica de login ----------
    private void intentarLogin() {
        String usuario = txtUsuario.getText();
        String clave = new String(txtClave.getPassword());

        if (usuario.trim().isEmpty() || clave.trim().isEmpty()) {
            mostrarError("Complete los dos campos.");
            return;
        }

        String rol = dao.iniciarSesion(usuario, clave);
        if (rol != null) {
            // Sesión correcta: abre el menú y cierra el login
            dispose();
            new MenuPrincipal().setVisible(true);
        } else {
            mostrarError("Usuario o contraseña incorrectos.");
            txtClave.setText("");
            sacudir();
        }
    }

    private void mostrarError(String msg) {
        lblMensaje.setText(msg);
    }

    // Sacude la ventana un poco cuando la contraseña es incorrecta
    private void sacudir() {
        int[] pasos = {-8, 8, -6, 6, -4, 4, -2, 2, 0};
        final int[] i = {0};
        int x = getLocation().x;
        int y = getLocation().y;
        timerSacudida = new Timer(30, e -> {
            setLocation(x + pasos[i[0]], y);
            i[0]++;
            if (i[0] >= pasos.length) {
                ((Timer) e.getSource()).stop();
                setLocation(x, y);
            }
        });
        timerSacudida.start();
    }
}