import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class Player {
    // === Poziția pe hartă ===
    private int x = 10, y = 70;

    // === Sprite-uri ===
    private BufferedImage idleDown, idleUp, idleLeft, idleRight;
    private BufferedImage walkDownFrame1, walkDownFrame4;
    private BufferedImage walkUpFrame1, walkUpFrame4;
    private BufferedImage walkLeftFrame1, walkLeftFrame4;
    private BufferedImage walkRightFrame1, walkRightFrame4;
    private BufferedImage attackRightFrame, attackLeftFrame;
    private BufferedImage currentFrame;

    // === Animație ===
    private long lastFrameChangeTime;
    private int animationPhase = 0;
    private boolean isMoving = false;
    private boolean isAttacking = false;
    private String currentDirection = "right";

    // === Viață ===
    private final int maxHealth = 10;
    private int health = maxHealth;

    // === Cheie colectată ===
    private static boolean hasKey = false;
    public static void setHasKey(boolean value) { hasKey = value; }
    public static boolean hasKey() { return hasKey; }

    // === Dimensiunea hărții (pentru limitarea mișcării) ===
    private int mapWidth = Integer.MAX_VALUE;
    private int mapHeight = Integer.MAX_VALUE;

    // === Constructor ===
    public Player() {
        loadSprites();
        currentFrame = idleRight;
    }

    // === Încarcă toate sprite-urile ===
    private void loadSprites() {
        try {
            BufferedImage sheet;

            sheet = ImageIO.read(new File("player/Char_idle_down (2).png"));
            idleDown = sheet.getSubimage(0, 0, 16, 16);
            sheet = ImageIO.read(new File("player/Char_idle_up.png"));
            idleUp = sheet.getSubimage(0, 0, 17, 16);
            sheet = ImageIO.read(new File("player/Char_idle_left.png"));
            idleLeft = sheet.getSubimage(0, 0, 16, 16);
            sheet = ImageIO.read(new File("player/Char_idle_right.png"));
            idleRight = sheet.getSubimage(0, 0, 16, 16);

            sheet = ImageIO.read(new File("player/Char_walk_down (2).png"));
            walkDownFrame1 = sheet.getSubimage(0, 0, 16, 16);
            walkDownFrame4 = sheet.getSubimage(48, 0, 16, 16);
            sheet = ImageIO.read(new File("player/Char_walk_up (1).png"));
            walkUpFrame1 = sheet.getSubimage(0, 0, 17, 16);
            walkUpFrame4 = sheet.getSubimage(48, 0, 17, 16);
            sheet = ImageIO.read(new File("player/Char_walk_left.png"));
            walkLeftFrame1 = sheet.getSubimage(0, 0, 16, 16);
            walkLeftFrame4 = sheet.getSubimage(48, 0, 16, 16);
            sheet = ImageIO.read(new File("player/Char_walk_right (1).png"));
            walkRightFrame1 = sheet.getSubimage(32, 0, 17, 16);
            walkRightFrame4 = sheet.getSubimage(80, 0, 16, 16);

            sheet = ImageIO.read(new File("player/Char_atk_right.png"));
            attackRightFrame = sheet.getSubimage(32, 0, 16, 18);
            sheet = ImageIO.read(new File("player/Char_atk_left.png"));
            attackLeftFrame = sheet.getSubimage(32, 0, 16, 18);

        } catch (IOException e) {
            System.err.println("Nu pot încărca sprite-urile pentru player.");
            e.printStackTrace();
        }
    }

    // === Mișcare în jos ===
    public void moveDown() {
        if (y + 32 < mapHeight) y += 16;
        startMoving("down");
    }

    // === Mișcare în sus ===
    public void moveUp() {
        if (y > 0) y -= 16;
        startMoving("up");
    }

    // === Mișcare în stânga ===
    public void moveLeft() {
        if (x > 0) x -= 16;
        startMoving("left");
    }

    // === Mișcare în dreapta ===
    public void moveRight() {
        if (x + 32 < mapWidth) x += 16;
        startMoving("right");
    }

    // === Pornește animația de mers ===
    private void startMoving(String direction) {
        if (!isMoving) animationPhase = 1;
        isMoving = true;
        currentDirection = direction;
        updateAnimation();
    }

    // === Începe atacul ===
    public void startAttack() {
        isAttacking = true;
        switch (currentDirection) {
            case "left" -> currentFrame = attackLeftFrame;
            case "right" -> currentFrame = attackRightFrame;
            case "up", "down" -> {
                currentFrame = attackRightFrame;
                currentDirection = "right";
            }
        }
    }

    // === Oprește atacul ===
    public void stopAttack() {
        isAttacking = false;
        animationPhase = 0;
        setIdleFrame();
    }

    // === Actualizează animația în funcție de stare ===
    private void updateAnimation() {
        if (isAttacking) {
            currentFrame = currentDirection.equals("left") ? attackLeftFrame : attackRightFrame;
            return;
        }

        long now = System.currentTimeMillis();
        if (now - lastFrameChangeTime > 200) {
            if (isMoving) {
                switch (animationPhase) {
                    case 0 -> { setIdleFrame(); animationPhase = 1; }
                    case 1 -> { setWalkingFrame1(); animationPhase = 2; }
                    case 2 -> { setWalkingFrame4(); animationPhase = 0; }
                }
            } else {
                setIdleFrame();
            }
            lastFrameChangeTime = now;
        }
    }

    // === Setează sprite idle ===
    private void setIdleFrame() {
        switch (currentDirection) {
            case "down" -> currentFrame = idleDown;
            case "up" -> currentFrame = idleUp;
            case "left" -> currentFrame = idleLeft;
            case "right" -> currentFrame = idleRight;
        }
    }

    // === Sprite pentru prima fază de mers ===
    private void setWalkingFrame1() {
        switch (currentDirection) {
            case "down" -> currentFrame = walkDownFrame1;
            case "up" -> currentFrame = walkUpFrame1;
            case "left" -> currentFrame = walkLeftFrame1;
            case "right" -> currentFrame = walkRightFrame1;
        }
    }

    // === Sprite pentru a doua fază de mers ===
    private void setWalkingFrame4() {
        switch (currentDirection) {
            case "down" -> currentFrame = walkDownFrame4;
            case "up" -> currentFrame = walkUpFrame4;
            case "left" -> currentFrame = walkLeftFrame4;
            case "right" -> currentFrame = walkRightFrame4;
        }
    }

    // === Oprește mișcarea ===
    public void stopMoving() {
        isMoving = false;
        animationPhase = 0;
        setIdleFrame();
    }

    // === Aplică damage jucătorului ===
    public void takeDamage(int dmg) {
        health -= dmg;
        if (health < 0) health = 0;
    }

    // === Verifică dacă e în viață ===
    public boolean isAlive() { return health > 0; }

    // === Reface viața complet ===
    public void restoreHealth() { health = maxHealth; }

    // === Desenează jucătorul + bara de viață ===
    public void draw(Graphics g) {
        if (currentFrame == null) return;

        // Bara de viață
        int barWidth = 32, barHeight = 4;
        g.setColor(Color.RED);
        g.fillRect(x, y - 6, barWidth, barHeight);
        g.setColor(Color.GREEN);
        int hpWidth = (int)((health / (float)maxHealth) * barWidth);
        g.fillRect(x, y - 6, hpWidth, barHeight);

        if (isAttacking) {
            int w = currentFrame.getWidth(), h = currentFrame.getHeight();
            g.drawImage(currentFrame, x, y - 1, x + w * 2, y - 1 + h * 2, 0, 0, w, h, null);
        } else {
            g.drawImage(currentFrame, x, y, 32, 32, null);
        }
    }

    // === Coliziune ===
    public Rectangle getBounds() { return new Rectangle(x, y, 32, 32); }

    // === Getteri / Setteri ===
    public int getX() { return x; }
    public int getY() { return y; }
    public int getHealth() { return health; }
    public void setX(int x) { this.x = x; }
    public void setY(int y) { this.y = y; }
    public void setHealth(int health) { this.health = health; }
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }
    public void setDirection(String dir) {
        currentDirection = dir;
        stopMoving();
    }
    public String getDirection() { return currentDirection; }

    // === Setează dimensiunile hărții (pentru coliziuni) ===
    public void setMapSize(int width, int height) {
        this.mapWidth = width;
        this.mapHeight = height;
    }

    // === Returnează dimensiunile hărții ===
    public int getMapWidth() { return mapWidth; }
    public int getMapHeight() { return mapHeight; }
}
