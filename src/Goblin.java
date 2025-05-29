import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.awt.geom.Rectangle2D;
import java.util.Random;

public class Goblin {
    private int x, y;
    private final int startX, startY;
    private BufferedImage spriteSheet, currentFrame;
    private final int frameWidth = 64, frameHeight = 64;
    private long lastFrameChangeTime;
    private final int frameDelay = 400;
    private int animationPhase = 0;
    private boolean isMoving = false, isAlive = true;
    private String direction = "down";

    private final Random random = new Random();
    private long lastMoveTime = 0;
    private final int moveCooldown = 500;

    private final int maxHealth = 10;
    private int health = maxHealth;

    private final int detectionRange = (int)(96 * 1.5);
    private final int attackRange = 32;
    private final int attackCooldown = 2000;
    private long lastAttackTime = 0;

    private JPanel panel; // Pentru coliziuni

    public Goblin(int startX, int startY) {
        this.x = startX;
        this.y = startY;
        this.startX = startX;
        this.startY = startY;
        try {
            spriteSheet = ImageIO.read(new File("goblin/goblinsword.png"));
        } catch (IOException e) {
            System.err.println("Nu am putut încărca spritesheetul goblinului!");
            e.printStackTrace();
        }
        setIdleFrame();
    }

    public void setPanel(JPanel panel) { this.panel = panel; }

    public void update(Player player) {
        if (!isAlive) return;

        long now = System.currentTimeMillis();

        double dx = player.getX() - x;
        double dy = player.getY() - y;
        double distance = Math.hypot(dx, dy);

        if (distance > attackRange) {
            if (now - lastMoveTime > moveCooldown) {
                if (distance <= detectionRange) {
                    if (Math.abs(dx) > Math.abs(dy)) {
                        if (dx > 0) moveRight();
                        else moveLeft();
                    } else {
                        if (dy > 0) moveDown();
                        else moveUp();
                    }
                } else {
                    if (random.nextInt(100) < 50) {
                        switch (random.nextInt(4)) {
                            case 0 -> moveUp();
                            case 1 -> moveDown();
                            case 2 -> moveLeft();
                            case 3 -> moveRight();
                        }
                    }
                }
                lastMoveTime = now;
            }
        } else {
            isMoving = false;
            if (Math.abs(dx) > Math.abs(dy)) {
                direction = dx > 0 ? "right" : "left";
            } else {
                direction = dy > 0 ? "down" : "up";
            }
            setIdleFrame();
        }

        if (distance <= attackRange && now - lastAttackTime > attackCooldown) {
            player.takeDamage(1);
            lastAttackTime = now;
        }

        if (isMoving) updateAnimation();
        else setIdleFrame();
    }

    public void takeDamage(int dmg) {
        health -= dmg;
        if (health <= 0) {
            health = 0;
            isAlive = false;
        }
    }

    public boolean isAlive() {
        return isAlive;
    }

    public Rectangle getBounds() {
        if (!isAlive) return new Rectangle(0, 0, 0, 0);
        return new Rectangle(x + 20, y + 20, 24, 24);
    }

    public boolean collides(Rectangle other) {
        return isAlive && getBounds().intersects(other);
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getHealth() { return health; }

    public void setX(int x) { this.x = x; }
    public void setY(int y) { this.y = y; }
    public void setHealth(int health) { this.health = health; }

    public void moveDown() {
        if (canMove(0, 16)) {
            y += 16;
            startMoving("down");
        }
    }

    public void moveUp() {
        if (canMove(0, -16)) {
            y -= 16;
            startMoving("up");
        }
    }

    public void moveLeft() {
        if (canMove(-16, 0)) {
            x -= 16;
            startMoving("left");
        }
    }

    public void moveRight() {
        if (canMove(16, 0)) {
            x += 16;
            startMoving("right");
        }
    }

    private boolean canMove(int dx, int dy) {
        Rectangle2D nextBox = new Rectangle2D.Double(
                x + dx + 20,
                y + dy + 20,
                24, 24
        );

        // Verificare coliziune cu obstacole Nivel 1
        if (panel != null && panel instanceof Game) {
            for (Shape shape : CollisionNivel1.OBSTACOLE) {
                if (shape.intersects(nextBox)) {
                    return false;
                }
            }
        }
        return true;
    }

    private void startMoving(String dir) {
        boolean wasIdle = !isMoving;
        isMoving = true;
        direction = dir;
        if (wasIdle) animationPhase = 1;
    }

    private void updateAnimation() {
        long now = System.currentTimeMillis();
        if (now - lastFrameChangeTime > frameDelay) {
            switch (animationPhase) {
                case 0 -> { setIdleFrame(); animationPhase = 1; }
                case 1 -> { setWalkFrame(2); animationPhase = 2; }
                case 2 -> { setWalkFrame(5); animationPhase = 0; }
            }
            lastFrameChangeTime = now;
        }
    }

    private void setIdleFrame() {
        currentFrame = getFrame(direction, 7);
        isMoving = false;
    }

    private void setWalkFrame(int frameIndex) {
        currentFrame = getFrame(direction, frameIndex);
    }

    private BufferedImage getFrame(String dir, int idx) {
        int row = switch (dir) {
            case "down" -> 0;
            case "left" -> 1;
            case "right" -> 2;
            case "up" -> 3;
            default -> 0;
        };
        return spriteSheet.getSubimage((idx - 1) * frameWidth, row * frameHeight, frameWidth, frameHeight);
    }

    public void draw(Graphics g) {
        if (!isAlive || currentFrame == null) return;

        int barW = 32, barH = 4;
        int barX = x + (64 - barW) / 2, barY = y - 10;

        g.setColor(Color.RED);
        g.fillRect(barX, barY, barW, barH);
        g.setColor(Color.GREEN);
        int hpW = (int)((health / (float)maxHealth) * barW);
        g.fillRect(barX, barY, hpW, barH);
        g.drawImage(currentFrame, x, y, 64, 64, null);
    }
}
