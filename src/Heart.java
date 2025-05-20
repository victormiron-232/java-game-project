import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class Heart {
    private int x, y;
    private BufferedImage image;

    public Heart(int x, int y) {
        this.x = x;
        this.y = y;
        try {
            image = ImageIO.read(new File("life/heart.png")); // modifică path-ul dacă e în alt folder
        } catch (Exception e) {
            System.out.println(" Nu pot încărca imaginea inimii.");
        }
    }

    public void draw(Graphics g) {
        int size=20;
        if (image != null) {
            g.drawImage(image, x, y, size, size, null);
        } else {
            g.setColor(Color.PINK);
            g.fillOval(x, y, size, size);
        }
    }

    // 🆕 Getteri necesari pentru salvare
    public int getX() { return x; }
    public int getY() { return y; }

    public Rectangle getBounds() {
        return new Rectangle(x, y, 32, 32);
    }
}
