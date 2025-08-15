import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Random;

public class CelebrationPanel extends JPanel {
    private ArrayList<Confetti> confettiList;
    private Timer timer;

    public CelebrationPanel() {
        setOpaque(false); 
        confettiList = new ArrayList<>();
        Random random = new Random();

        // Confetti
        for (int i = 0; i < 100; i++) {
            int x = random.nextInt(800);
            int y = random.nextInt(600);
            int size = random.nextInt(10) + 5;
            Color color = new Color(random.nextInt(256), random.nextInt(256), random.nextInt(256));
            confettiList.add(new Confetti(x, y, size, color));
        }

        // Timer
        timer = new Timer(30, e -> {
            for (Confetti confetti : confettiList) {
                confetti.fall();
            }
            repaint();
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // Draw confetti
        for (Confetti confetti : confettiList) {
            g2d.setColor(confetti.getColor());
            g2d.fillOval(confetti.getX(), confetti.getY(), confetti.getSize(), confetti.getSize());
        }
    }

    public void startAnimation() {
        timer.start();
    }

    public void stopAnimation() {
        timer.stop();
    }

    // Confetti class to manage each piece of confetti
    private static class Confetti {
        private int x, y, size;
        private final Color color;
        private final Random random = new Random();

        public Confetti(int x, int y, int size, Color color) {
            this.x = x;
            this.y = y;
            this.size = size;
            this.color = color;
        }

        public void fall() {
            y += random.nextInt(5) + 2; // Move down
            if (y > 600) y = 0; // Reset to the top if it falls off screen
        }

        public int getX() {
            return x;
        }

        public int getY() {
            return y;
        }

        public int getSize() {
            return size;
        }

        public Color getColor() {
            return color;
        }
    }
}
