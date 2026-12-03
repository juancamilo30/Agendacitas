package vista;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.JPanel;
import javax.swing.Timer;

public class FondoAnimado extends JPanel {

    private static final String TITULO = "Bienvenido al sistema de Agenda de Citas";
    private static final String SUBTITULO = "Seleccione una opción del menú lateral";
    private static final String AYUDA = "Mueve el mouse y haz clic para interactuar";

    // Ajustes que puedes cambiar para probar
    private static final int NUM_PARTICULAS = 70;
    private static final double DIST_ENLACE = 120;   // distancia para unir partículas
    private static final double RADIO_MOUSE = 160;   // alcance del mouse

    private static final Color AZUL = new Color(41, 128, 185);
    private static final Color AZUL_OSCURO = new Color(21, 101, 160);
    private static final Color VERDE = new Color(39, 174, 96);
    private static final Color TEXTO = new Color(44, 62, 80);
    private static final Color GRIS = new Color(127, 140, 141);

    private final List<Particula> particulas = new ArrayList<>();
    private final List<Onda> ondas = new ArrayList<>();
    private final Random rnd = new Random();
    private final Timer timer;
    private final long inicio = System.currentTimeMillis();

    private int mouseX = 0;
    private int mouseY = 0;
    private boolean mouseDentro = false;
    private double desvioX = 0;   // desplazamiento suave del texto (efecto profundidad)
    private double desvioY = 0;

    private static class Particula {
        double x, y;       // posición
        double vx, vy;     // velocidad actual
        double bvx, bvy;   // velocidad base (a la que vuelve)
        double r;          // radio
    }

    private static class Onda {
        final double x, y;
        double radio = 0;

        Onda(double x, double y) {
            this.x = x;
            this.y = y;
        }
    }

    public FondoAnimado() {
        setOpaque(true);

        MouseAdapter raton = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                actualizarMouse(e);
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                actualizarMouse(e);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                actualizarMouse(e);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                mouseDentro = false;
            }

            @Override
            public void mousePressed(MouseEvent e) {
                clic(e.getX(), e.getY());
            }
        };
        addMouseListener(raton);
        addMouseMotionListener(raton);

        // Unos 60 cuadros por segundo
        timer = new Timer(16, e -> {
            avanzar();
            repaint();
        });
    }

    // La animación solo corre mientras el panel está en pantalla
    @Override
    public void addNotify() {
        super.addNotify();
        timer.start();
    }

    @Override
    public void removeNotify() {
        timer.stop();
        super.removeNotify();
    }

    private void actualizarMouse(MouseEvent e) {
        mouseX = e.getX();
        mouseY = e.getY();
        mouseDentro = true;
    }

    private void clic(int x, int y) {
        ondas.add(new Onda(x, y));
        // Empuje fuerte a las partículas cercanas
        for (Particula p : particulas) {
            double dx = p.x - x;
            double dy = p.y - y;
            double d = Math.sqrt(dx * dx + dy * dy);
            if (d < 260 && d > 0.1) {
                double f = (1 - d / 260) * 6;
                p.vx += dx / d * f;
                p.vy += dy / d * f;
            }
        }
    }

    // ---------- Lógica de movimiento ----------
    private void crearParticulas() {
        for (int i = 0; i < NUM_PARTICULAS; i++) {
            Particula p = new Particula();
            p.x = rnd.nextDouble() * getWidth();
            p.y = rnd.nextDouble() * getHeight();
            p.bvx = (rnd.nextDouble() - 0.5) * 0.8;
            p.bvy = (rnd.nextDouble() - 0.5) * 0.8;
            p.vx = p.bvx;
            p.vy = p.bvy;
            p.r = 2 + rnd.nextDouble() * 3;
            particulas.add(p);
        }
    }

    private void avanzar() {
        if (particulas.isEmpty() && getWidth() > 0) {
            crearParticulas();
        }

        for (Particula p : particulas) {
            // El mouse aparta las partículas cercanas
            if (mouseDentro) {
                double dx = p.x - mouseX;
                double dy = p.y - mouseY;
                double d = Math.sqrt(dx * dx + dy * dy);
                if (d < RADIO_MOUSE && d > 0.1) {
                    double f = (1 - d / RADIO_MOUSE) * 0.5;
                    p.vx += dx / d * f;
                    p.vy += dy / d * f;
                }
            }

            // La velocidad vuelve poco a poco a su valor normal
            p.vx += (p.bvx - p.vx) * 0.03;
            p.vy += (p.bvy - p.vy) * 0.03;

            p.x += p.vx;
            p.y += p.vy;

            // Rebotan en los bordes
            if (p.x < 0) {
                p.x = 0;
                p.vx = Math.abs(p.vx);
                p.bvx = Math.abs(p.bvx);
            } else if (p.x > getWidth()) {
                p.x = getWidth();
                p.vx = -Math.abs(p.vx);
                p.bvx = -Math.abs(p.bvx);
            }
            if (p.y < 0) {
                p.y = 0;
                p.vy = Math.abs(p.vy);
                p.bvy = Math.abs(p.bvy);
            } else if (p.y > getHeight()) {
                p.y = getHeight();
                p.vy = -Math.abs(p.vy);
                p.bvy = -Math.abs(p.bvy);
            }
        }

        // Las ondas crecen hasta desaparecer
        ondas.removeIf(o -> {
            o.radio += 5;
            return o.radio > 280;
        });

        // Movimiento suave del texto según la posición del mouse
        double objX = mouseDentro
                ? (mouseX - getWidth() / 2.0) / Math.max(1, getWidth()) * 24 : 0;
        double objY = mouseDentro
                ? (mouseY - getHeight() / 2.0) / Math.max(1, getHeight()) * 16 : 0;
        desvioX += (objX - desvioX) * 0.08;
        desvioY += (objY - desvioY) * 0.08;
    }

    // ---------- Dibujo ----------
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        g2.setPaint(new GradientPaint(0, 0, new Color(236, 240, 241),
                w, h, new Color(206, 228, 244)));
        g2.fillRect(0, 0, w, h);

        dibujarRed(g2);
        dibujarOndas(g2);
        dibujarLuzMouse(g2);
        dibujarTextos(g2, w, h);

        g2.dispose();
    }

    private void dibujarRed(Graphics2D g2) {
        // Líneas entre partículas cercanas
        g2.setStroke(new BasicStroke(1f));
        for (int i = 0; i < particulas.size(); i++) {
            Particula a = particulas.get(i);
            for (int j = i + 1; j < particulas.size(); j++) {
                Particula b = particulas.get(j);
                double dx = a.x - b.x;
                double dy = a.y - b.y;
                double d2 = dx * dx + dy * dy;
                if (d2 < DIST_ENLACE * DIST_ENLACE) {
                    int alpha = Math.max(0,
                            (int) (110 * (1 - Math.sqrt(d2) / DIST_ENLACE)));
                    g2.setColor(new Color(41, 128, 185, alpha));
                    g2.draw(new Line2D.Double(a.x, a.y, b.x, b.y));
                }
            }
        }

        // Líneas desde el mouse hacia las partículas cercanas
        if (mouseDentro) {
            g2.setStroke(new BasicStroke(1.5f));
            for (Particula p : particulas) {
                double d = Math.hypot(p.x - mouseX, p.y - mouseY);
                if (d < RADIO_MOUSE) {
                    int alpha = Math.max(0, (int) (200 * (1 - d / RADIO_MOUSE)));
                    g2.setColor(new Color(21, 101, 160, alpha));
                    g2.draw(new Line2D.Double(p.x, p.y, mouseX, mouseY));
                }
            }
        }

        // Las partículas
        g2.setColor(new Color(41, 128, 185, 170));
        for (Particula p : particulas) {
            g2.fill(new Ellipse2D.Double(p.x - p.r, p.y - p.r, p.r * 2, p.r * 2));
        }
    }

    private void dibujarOndas(Graphics2D g2) {
        g2.setStroke(new BasicStroke(2.5f));
        for (Onda o : ondas) {
            int alpha = Math.max(0, (int) (160 * (1 - o.radio / 280)));
            g2.setColor(new Color(39, 174, 96, alpha));
            g2.draw(new Ellipse2D.Double(o.x - o.radio, o.y - o.radio,
                    o.radio * 2, o.radio * 2));
        }
    }

    private void dibujarLuzMouse(Graphics2D g2) {
        if (!mouseDentro) {
            return;
        }
        g2.setPaint(new RadialGradientPaint(
                new Point2D.Float(mouseX, mouseY), 120f,
                new float[]{0f, 1f},
                new Color[]{new Color(41, 128, 185, 70), new Color(41, 128, 185, 0)}));
        g2.fill(new Ellipse2D.Double(mouseX - 120, mouseY - 120, 240, 240));
    }

    private void dibujarTextos(Graphics2D g2, int w, int h) {
        double t = (System.currentTimeMillis() - inicio) / 1000.0;

        // Ajusta el tamaño de letra para que el título quepa en el ancho
        int tam = 30;
        Font fuente = null;
        FontMetrics fm = null;
        do {
            fuente = new Font("Segoe UI", Font.BOLD, tam);
            fm = g2.getFontMetrics(fuente);
            tam--;
        } while (fm.stringWidth(TITULO) > w - 40 && tam > 12);

        g2.setFont(fuente);
        double x = (w - fm.stringWidth(TITULO)) / 2.0 + desvioX;
        double yBase = h / 2.0 + desvioY;

        // Título dibujado letra por letra: ondula y reacciona al mouse
        for (int i = 0; i < TITULO.length(); i++) {
            String letra = String.valueOf(TITULO.charAt(i));
            int ancho = fm.stringWidth(letra);
            double centroX = x + ancho / 2.0;

            double onda = Math.sin(t * 2 + i * 0.35) * 2;
            double cerca = 0;
            if (mouseDentro) {
                double d = Math.hypot(mouseX - centroX, mouseY - yBase);
                cerca = Math.max(0, 1 - d / 130);
            }
            double y = yBase + onda - cerca * 16;

            g2.setColor(mezclar(TEXTO, AZUL, cerca));
            g2.drawString(letra, (float) x, (float) y);
            x += ancho;
        }

        // Subtítulo que "respira"
        Font fSub = new Font("Segoe UI", Font.PLAIN, 16);
        g2.setFont(fSub);
        FontMetrics fmSub = g2.getFontMetrics();
        int alpha = (int) (170 + 60 * Math.sin(t * 2));
        g2.setColor(new Color(127, 140, 141, Math.max(0, Math.min(255, alpha))));
        g2.drawString(SUBTITULO,
                (float) ((w - fmSub.stringWidth(SUBTITULO)) / 2.0 + desvioX * 0.5),
                (float) (yBase + 40 + desvioY * 0.5));

        // Pista en la parte de abajo
        Font fAyuda = new Font("Segoe UI", Font.ITALIC, 13);
        g2.setFont(fAyuda);
        FontMetrics fmAyuda = g2.getFontMetrics();
        g2.setColor(new Color(127, 140, 141, 170));
        g2.drawString(AYUDA, (w - fmAyuda.stringWidth(AYUDA)) / 2f, h - 24f);
    }

    // Mezcla dos colores: f = 0 devuelve a, f = 1 devuelve b
    private static Color mezclar(Color a, Color b, double f) {
        f = Math.max(0, Math.min(1, f));
        return new Color(
                (int) (a.getRed() + (b.getRed() - a.getRed()) * f),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * f),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * f));
    }
}