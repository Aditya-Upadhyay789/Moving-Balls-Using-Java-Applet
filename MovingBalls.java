import java.applet.Applet;
import java.awt.*;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.JFrame;

public class MovingBalls extends Applet implements Runnable {
    private ArrayList<ShapeObject> shapes;
    private Thread t;
    private Image offScreenImage;
    private Graphics offScreenGraphics;
    private Random random;

    // ShapeObject class for different shapes
    class ShapeObject {
        int x, y, size;
        int speedX, speedY;
        Color color;
        boolean bouncing;
        String type; // "ball", "rect", "triangle", "oval", "star", "hex"

        ShapeObject(int x, int y, int size, int speedX, int speedY, Color color, boolean bouncing, String type) {
            this.x = x;
            this.y = y;
            this.size = size;
            this.speedX = speedX;
            this.speedY = speedY;
            this.color = color;
            this.bouncing = bouncing;
            this.type = type;
        }

        void move(int width, int height) {
            if (width <= 0) width = 800;
            if (height <= 0) height = 600;

            x += speedX;
            y += speedY;

            if (bouncing) {
                if (x <= 0 || x + size >= width) speedX = -speedX;
                if (y <= 0 || y + size >= height) speedY = -speedY;
            } else {
                if (x > width) x = -size;
                if (x < -size) x = width;
                if (y > height) y = -size;
                if (y < -size) y = height;
            }
        }

        void draw(Graphics2D g2d) {
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            GradientPaint gradient = new GradientPaint(
                x, y, color.brighter(),
                x + size, y + size, color.darker()
            );
            g2d.setPaint(gradient);

            switch (type) {
                case "ball":
                    g2d.fillOval(x, y, size, size);
                    break;
                case "rect":
                    g2d.fillRoundRect(x, y, size, size, 15, 15);
                    break;
                case "oval":
                    g2d.fillOval(x, y, size + 20, size - 10);
                    break;
                case "triangle":
                    Polygon tri = new Polygon();
                    tri.addPoint(x + size / 2, y);
                    tri.addPoint(x, y + size);
                    tri.addPoint(x + size, y + size);
                    g2d.fillPolygon(tri);
                    break;
                case "star":
                    Polygon star = createStar(x + size / 2, y + size / 2, size / 2, size / 4, 5);
                    g2d.fillPolygon(star);
                    break;
                case "hex":
                    Polygon hex = new Polygon();
                    for (int i = 0; i < 6; i++) {
                        int px = (int) (x + size / 2 + (size / 2) * Math.cos(i * Math.PI / 3));
                        int py = (int) (y + size / 2 + (size / 2) * Math.sin(i * Math.PI / 3));
                        hex.addPoint(px, py);
                    }
                    g2d.fillPolygon(hex);
                    break;
            }

            // Shine effect
            g2d.setColor(new Color(255, 255, 255, 100));
            g2d.fillOval(x + size / 4, y + size / 4, size / 4, size / 4);
        }

        Polygon createStar(int centerX, int centerY, int outerRadius, int innerRadius, int points) {
            double angle = Math.PI / points;
            Polygon star = new Polygon();
            for (int i = 0; i < 2 * points; i++) {
                int r = (i % 2 == 0) ? outerRadius : innerRadius;
                int x = (int) (centerX + Math.cos(i * angle) * r);
                int y = (int) (centerY + Math.sin(i * angle) * r);
                star.addPoint(x, y);
            }
            return star;
        }
    }

    @Override
    public void init() {
        shapes = new ArrayList<>();
        random = new Random();

        // 3 bouncing balls only (removed 3)
        shapes.add(new ShapeObject(100, 80, 40, 4, 3, new Color(255, 59, 59), true, "ball"));
        shapes.add(new ShapeObject(200, 150, 50, -3, 4, new Color(59, 59, 255), true, "ball"));
        shapes.add(new ShapeObject(300, 220, 45, 3, -4, new Color(0, 255, 200), true, "ball"));

        // 5 new different shapes
        shapes.add(new ShapeObject(100, 300, 50, 3, 2, new Color(255, 215, 0), true, "rect"));
        shapes.add(new ShapeObject(400, 200, 60, 4, 3, new Color(255, 105, 180), true, "triangle"));
        shapes.add(new ShapeObject(600, 150, 55, -5, 2, new Color(0, 255, 127), false, "oval"));
        shapes.add(new ShapeObject(250, 350, 70, 5, 4, new Color(138, 43, 226), true, "star"));
        shapes.add(new ShapeObject(500, 300, 65, -3, 3, new Color(255, 140, 0), true, "hex"));
    }

    @Override
    public void start() {
        if (t == null) {
            t = new Thread(this);
            t.start();
        }
    }
    @Override
    public void update(Graphics g) {
        if (offScreenImage == null || offScreenGraphics == null ||
            offScreenImage.getWidth(this) != getWidth() ||
            offScreenImage.getHeight(this) != getHeight()) {
            offScreenImage = createImage(getWidth(), getHeight());
            offScreenGraphics = offScreenImage.getGraphics();
        }
        paint(offScreenGraphics);
        g.drawImage(offScreenImage, 0, 0, this);
    }

    @Override
    public void paint(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Background gradient
        GradientPaint bg = new GradientPaint(0, 0, new Color(15, 20, 40), getWidth(), getHeight(), new Color(50, 70, 120));
        g2d.setPaint(bg);
        g2d.fillRect(0, 0, getWidth(), getHeight());

        // Draw all shapes
        for (ShapeObject s : shapes) {
            s.draw(g2d);
        }

        // Display info
        g.setColor(Color.WHITE);
        g.setFont(new Font("Segoe UI", Font.BOLD, 16));
        g.drawString("Moving Balls Animation - " + shapes.size() + " objects", 15, 25);
    }

    @Override
    public void run() {
        while (true) {
            int width = getWidth() > 0 ? getWidth() : 800;
            int height = getHeight() > 0 ? getHeight() : 600;

            for (ShapeObject s : shapes) {
                s.move(width, height);
            }

            repaint();

            try {
                Thread.sleep(16);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    // Run inside JFrame
    public static void main(String[] args) {
        MovingBalls applet = new MovingBalls();
        applet.init();

        JFrame frame = new JFrame("Moving Balls Animation");
        frame.setSize(800, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.add(applet);
        frame.setVisible(true);

        applet.start();
    }
}