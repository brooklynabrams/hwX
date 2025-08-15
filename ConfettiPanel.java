import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.io.Serializable;

public class ConfettiPanel extends JPanel {
    private List<Shape> confetti = new ArrayList<>();
    private Timer timer;
    private Random random = new Random();

    public ConfettiPanel() {
        setOpaque(false); // Allow transparency over other UI components

        // Timer to move confetti
        timer = new Timer(30, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                for (Shape s : confetti) {
                    if (s instanceof java.awt.geom.Ellipse2D) {
                        java.awt.geom.Ellipse2D circle = (java.awt.geom.Ellipse2D) s;
                        circle.setFrame(circle.getX(), circle.getY() + 5, circle.getWidth(), circle.getHeight());
                    }
                }
                confetti.removeIf(s -> s.getBounds().y > getHeight()); 
                repaint();
            }
        });
        timer.start();
    }

    // Add circle confetti
    public void startConfetti() {
        for (int i = 0; i < 100; i++) {
            int x = random.nextInt(getWidth());
            int y = random.nextInt(100); // Start above the panel
            int diameter = 10 + random.nextInt(10); // Random diameter between 10 and 20
            confetti.add(new java.awt.geom.Ellipse2D.Float(x, y, diameter, diameter)); // Use Ellipse2D for circles
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        for (Shape s : confetti) {
            g2.setColor(new Color(random.nextInt(256), random.nextInt(256), random.nextInt(256)));
            g2.fill(s); 
        }
    }

    public void stopConfetti() {
        timer.stop();
        confetti.clear();
        repaint();
    }
}
