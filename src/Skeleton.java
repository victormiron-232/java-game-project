import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class Skeleton {
    private int x, y;
    private BufferedImage sheetDown, sheetUp, sheetLeft, sheetRight;
    private BufferedImage currentFrame;
    private long lastFrameChangeTime;
    private int animationPhase = 0;
    private boolean isMoving = false;
    private String direction = "down";

    // timpi și pași
    private long lastMoveTime = 0;
    private static final int TILE_SIZE       = 32;
    private static final int STEP            = TILE_SIZE / 2;
    private static final int DETECTION_RANGE = TILE_SIZE * 6;
    private static final int ATTACK_RANGE    = TILE_SIZE;
    private static final int MOVE_COOLDOWN   = 500;
    private static final int ATTACK_COOLDOWN = 2000;
    private static final int FRAME_DELAY     = 400;

    // viață
    private final int maxHealth = 5;
    private int health = maxHealth;
    private long lastAttackTime = 0;

    // 🔹 Constructor standard (joc nou)
    public Skeleton(int startX, int startY) {
        this.x = startX;
        this.y = startY;
        this.health = maxHealth;
        loadSprites();
        setFrame(1);
    }

    // 🔹 Constructor pentru încărcare din salvare
    public Skeleton(int startX, int startY, int health) {
        this.x = startX;
        this.y = startY;
        this.health = health;
        loadSprites();
        setFrame(1);
    }

    // 🔁 Încărcare sprite-uri din fișiere
    private void loadSprites() {
        try {
            sheetRight = ImageIO.read(new File("skeleton/Skel_walk_right.png"));
            sheetLeft  = ImageIO.read(new File("skeleton/Skel_walk_left.png"));
            sheetUp    = ImageIO.read(new File("skeleton/Skel_walk_up.png"));
            sheetDown  = ImageIO.read(new File("skeleton/Skel_walk_down.png"));
        } catch (IOException e) {
            throw new RuntimeException("Nu am putut încărca sprite-sheet-urile skeleton!", e);
        }
    }

    // 🔁 Actualizare logică: mișcare, coliziuni, atac, animație
    public void update(Player player) {
        if (!isAlive()) return;

        long now = System.currentTimeMillis();
        double dx = player.getX() - x;
        double dy = player.getY() - y;
        double dist = Math.hypot(dx, dy);

        // 1. Atac dacă se intersectează cu jucătorul și a trecut cooldownul
        if (getBounds().intersects(player.getBounds()) &&
                now - lastAttackTime > ATTACK_COOLDOWN &&
                player.isAlive()) {
            player.takeDamage(2);
            lastAttackTime = now;
            System.out.println("💥 Skeleton a atacat playerul! HP: " + player.getHealth());
        }

        // 2. Mișcare către jucător dacă este în raza de detecție
        isMoving = false;
        if (dist <= DETECTION_RANGE && now - lastMoveTime > MOVE_COOLDOWN) {
            lastMoveTime = now;

            int newX = x, newY = y;
            if (Math.abs(dx) > Math.abs(dy)) {
                if (dx > 0) { direction = "right"; newX += STEP; }
                else        { direction = "left";  newX -= STEP; }
            } else {
                if (dy > 0) { direction = "down";  newY += STEP; }
                else        { direction = "up";    newY -= STEP; }
            }

            // verificăm coliziunea cu ziduri (tile == 2)
            int tx = newX / TILE_SIZE;
            int ty = newY / TILE_SIZE;
            boolean wall = ty < 0 || ty >= HartaNivel2.MATRICE.length ||
                    tx < 0 || tx >= HartaNivel2.MATRICE[0].length ||
                    HartaNivel2.MATRICE[ty][tx] == 2;

            // 🔥 Nu mai evităm coliziunea cu jucătorul
            if (!wall) {
                x = newX;
                y = newY;
                isMoving = true;
            }
        }

        // 3. Animație mers
        if (isMoving) {
            if (now - lastFrameChangeTime > FRAME_DELAY) {
                animationPhase = (animationPhase + 1) % 2;
                lastFrameChangeTime = now;
            }
            setFrame(animationPhase == 0 ? 1 : 4);
        } else {
            animationPhase = 0;
            setFrame(1);
        }
    }

    // 🔁 Setează frame-ul curent pentru direcția de mers
    private void setFrame(int frameIndex) {
        int subX = (frameIndex - 1) * (TILE_SIZE / 2);
        BufferedImage sheet = switch (direction) {
            case "up"    -> sheetUp;
            case "left"  -> sheetLeft;
            case "right" -> sheetRight;
            default      -> sheetDown;
        };
        currentFrame = sheet.getSubimage(subX, 0, TILE_SIZE / 2, TILE_SIZE / 2);
    }

    // 🔁 Desenează skeletonul și bara de viață
    public void draw(Graphics g) {
        if (!isAlive()) return;

        // bară viață
        int barW = TILE_SIZE, barH = 4;
        int bx = x, by = y - barH - 2;
        g.setColor(Color.RED);
        g.fillRect(bx, by, barW, barH);
        g.setColor(Color.GREEN);
        int hw = (int)((health / (float)maxHealth) * barW);
        g.fillRect(bx, by, hw, barH);

        // sprite
        g.drawImage(currentFrame, x, y, TILE_SIZE, TILE_SIZE, null);
    }

    // === Getteri & Setteri ===
    public int getX() { return x; }
    public int getY() { return y; }
    public int getHealth() { return health; }
    public void setHealth(int health) { this.health = health; }

    public Rectangle getBounds() { return new Rectangle(x, y, TILE_SIZE, TILE_SIZE); }
    public void takeDamage(int dmg) { health = Math.max(0, health - dmg); }
    public boolean isAlive() { return health > 0; }
}
