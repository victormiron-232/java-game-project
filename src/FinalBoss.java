import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class FinalBoss {
    private int x, y;
    private BufferedImage[] walkDown  = new BufferedImage[4];
    private BufferedImage[] walkLeft  = new BufferedImage[4];
    private BufferedImage[] walkRight = new BufferedImage[4];
    private BufferedImage[] walkUp    = new BufferedImage[4];
    private BufferedImage currentFrame;
    private int animationIndex = 0;
    private long lastFrameTime = 0;
    private long lastMoveTime = 0;
    private long lastAttackTime = 0;

    private static final int TILE_SIZE = 32;
    private static final int STEP = TILE_SIZE / 2;
    private static final int DETECTION_RANGE = TILE_SIZE * 8;
    private static final int ATTACK_COOLDOWN = 1500;
    private static final int MOVE_COOLDOWN = 500;
    private static final int FRAME_DELAY = 150;

    private int maxHealth = 20;
    private int health = maxHealth;
    private String direction = "down";

    public FinalBoss(int startX, int startY) {
        this.x = startX;
        this.y = startY;
        loadSprites();
        currentFrame = walkDown[0];
    }

    private void loadSprites() {
        try {
            BufferedImage sheet = ImageIO.read(new File("FinalBoss/attack - pitchfork.png"));

            for (int i = 0; i < 4; i++) {
                walkDown[i]  = sheet.getSubimage(i * 64, 0      , 64, 64);
                walkLeft[i]  = sheet.getSubimage(i * 64, 64     , 64, 64);
                walkRight[i] = sheet.getSubimage(i * 64, 64 * 2 , 64, 64);
                walkUp[i]    = sheet.getSubimage(i * 64, 64 * 3 , 64, 64);
            }
        } catch (IOException e) {
            System.err.println("Eroare la încărcarea sprite-ului bossului!");
            e.printStackTrace();
        }
    }

    public void update(Player player) {
        if (!isAlive()) return;

        long now = System.currentTimeMillis();

        // === Atac prin coliziune ===
        Rectangle bossRect = new Rectangle(x, y, 64, 64);
        if (bossRect.intersects(player.getBounds()) && now - lastAttackTime > ATTACK_COOLDOWN) {
            player.takeDamage(3);
            lastAttackTime = now;
        }

        // === Mișcare spre jucător ===
        double dx = player.getX() - x;
        double dy = player.getY() - y;
        double dist = Math.hypot(dx, dy);

        if (dist <= DETECTION_RANGE && now - lastMoveTime > MOVE_COOLDOWN) {
            lastMoveTime = now;
            int newX = x, newY = y;

            if (Math.abs(dx) > Math.abs(dy)) {
                if (dx > 0) {
                    newX = x + STEP;
                    direction = "right";
                } else {
                    newX = x - STEP;
                    direction = "left";
                }
            } else {
                if (dy > 0) {
                    newY = y + STEP;
                    direction = "down";
                } else {
                    newY = y - STEP;
                    direction = "up";
                }
            }

            Rectangle nextRect = new Rectangle(newX, newY, 32, 32);
            if (!nextRect.intersects(player.getBounds())) {
                x = newX;
                y = newY;
            }
        }

        // === Animație ===
        if (now - lastFrameTime > FRAME_DELAY) {
            animationIndex = (animationIndex + 1) % 4;
            lastFrameTime = now;
            currentFrame = switch (direction) {
                case "up"    -> walkUp[animationIndex];
                case "down"  -> walkDown[animationIndex];
                case "left"  -> walkLeft[animationIndex];
                case "right" -> walkRight[animationIndex];
                default      -> walkDown[0];
            };
        }
    }

    public void draw(Graphics g) {
        if (!isAlive()) return;

        // health bar
        g.setColor(Color.RED);
        g.fillRect(x, y - 8, 64, 5);
        g.setColor(Color.GREEN);
        int hpBar = (int)((health / (float) maxHealth) * 64);
        g.fillRect(x, y - 8, hpBar, 5);

        // desenare boss
        g.drawImage(currentFrame, x, y, 64, 64, null);
    }

    //===Getere si setere===
    public int getX() { return this.x; }
    public void setX(int x) { this.x = x; }
    public int getY() { return this.y; }
    public void setY(int y) { this.y = y; }
    public int getHealth() { return this.health; }
    public void setHealth(int health) { this.health = health; }
    public Rectangle getBounds() {
        return new Rectangle(x, y, 64, 64);
    }

    public void takeDamage(int dmg) {
        health -= dmg;
        if (health < 0) {
            health = 0;
        }
    }

    public boolean isAlive() { return health > 0; }
}
