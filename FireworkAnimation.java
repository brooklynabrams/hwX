import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Random;
public class FireworkAnimation extends JPanel{
    private ArrayList<Firework> fireworks = new ArrayList<>();

    public FireworkAnimation() {
        setOpaque(false);
        Timer timer = new Timer(20, e -> {
            // Update all fireworks
            for (Firework firework : fireworks) {
                firework.update();
            }
            // Repaint to create animation effect
            repaint();
        });
        timer.start();
    }

    // Method to trigger a firework
    public void triggerFirework(int x, int y) {
        fireworks.add(new Firework(x, y));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Draw all fireworks
        for (Firework firework : fireworks) {
            firework.draw(g);
        }
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Fireworks");
        FireworkAnimation animationPanel = new FireworkAnimation();
        frame.add(animationPanel);
        frame.setSize(800, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
        animationPanel.triggerFirework(400, 300);  // Winner's location
    }
}

class Firework {
    private int x, y; // Position of the firework
    private ArrayList<Particle> particles = new ArrayList<>();
    private Random random = new Random();

    public Firework(int x, int y) {
        this.x = x;
        this.y = y;

        // Create particles for the firework
        for (int i = 0; i < 200; i++) {
            particles.add(new Particle(x, y));
        }
    }

    public void update() {
        for (Particle particle : particles) {
            particle.update();
        }

        particles.removeIf(p -> !p.isVisible());
    }

    // Draw the firework particles
    public void draw(Graphics g) {
        for (Particle particle : particles) {
            particle.draw(g);
        }
    }
}

class Particle {
    private int x, y;
    private int dx, dy;
    private Color color;
    private int life;

    public Particle(int x, int y) {
        this.x = x;
        this.y = y;
        this.dx = (new Random().nextInt(10) - 5); // Random horizontal speed
        this.dy = (new Random().nextInt(10) - 5); // Random vertical speed
        this.color = new Color(new Random().nextInt(256), new Random().nextInt(256), new Random().nextInt(256));
        this.life = 200; // How long the particle lasts
    }

    // Update particle position and life
    public void update() {
        x += dx;
        y += dy;
        life--;
    }

    // Check if particle is still visible
    public boolean isVisible() {
        return life > 0;
    }

    // Draw the particle as a circle
    public void draw(Graphics g) {
        g.setColor(color);
        g.fillOval(x, y, 10, 10);
    }
}