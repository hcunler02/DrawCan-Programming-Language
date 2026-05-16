package src;
import javax.swing.JPanel;
import java.awt.*;
import java.awt.image.BufferedImage;

public class TurtleCanvas extends JPanel {
    private BufferedImage image;
    private Graphics2D g2d;
    private double x = 400; 
    private double y = 300; 
    private double angle = -90; 
    private Color currentColor = Color.BLACK;
    private boolean isPenDown = true;

    public TurtleCanvas(int width, int height) {
        setPreferredSize(new Dimension(width, height));
        image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        g2d = image.createGraphics();
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, width, height);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setStroke(new BasicStroke(3.0f)); 
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(image, 0, 0, null);
        g.setColor(Color.RED);
        g.fillOval((int)x - 5, (int)y - 5, 10, 10);
    }

    public void forward(double distance) {
        double radians = Math.toRadians(angle);
        double newX = x + distance * Math.cos(radians);
        double newY = y + distance * Math.sin(radians);
        if (isPenDown) {
            g2d.setColor(currentColor);
            g2d.drawLine((int)x, (int)y, (int)newX, (int)newY);
        }
        x = newX; y = newY;
        repaint(); 
    }

  
    public void backward(double distance) { forward(-distance); }

    public void right(double degrees) { angle += degrees; repaint(); }
    public void left(double degrees) { angle -= degrees; repaint(); }
    public void setPenDown(boolean down) { isPenDown = down; }
    
    public void setColor(String colorName) {
        switch (colorName.toUpperCase()) {
            case "KIRMIZI": currentColor = Color.RED; break;
            case "MAVI": currentColor = Color.BLUE; break;
            case "YESIL": currentColor = Color.GREEN; break;
            case "SARI": currentColor = Color.YELLOW; break;
            case "SIYAH": currentColor = Color.BLACK; break;
            default: currentColor = Color.BLACK;
        }
    }

    public void waitTime(int milliseconds) {
        try { Thread.sleep(milliseconds); } 
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}