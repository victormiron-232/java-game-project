import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class Player {
    private int x, y; // Coordonatele player-ului în pixeli

    // Sprite-uri pentru fiecare direcție
    private BufferedImage idleDown, idleUp, idleLeft, idleRight;
    private BufferedImage walkDownFrame1, walkDownFrame4;
    private BufferedImage walkUpFrame1, walkUpFrame4;
    private BufferedImage walkLeftFrame1, walkLeftFrame4;
    private BufferedImage walkRightFrame1, walkRightFrame4;

    private BufferedImage currentFrame; // Frame-ul curent desenat
    private long lastFrameChangeTime; // Timpul ultimului schimb de frame
    private int animationPhase = 0; // 0 = idle, 1 = picior drept, 2 = picior stâng
    private boolean isMoving = false; // Indică dacă player-ul se mișcă
    private String currentDirection = "right"; // Direcția curentă (default: right)

    public Player() {
        // Poziția inițială pe hartă (pixel 0,0)
        this.x = 10;
        this.y = 70;
        loadSprites();
        currentFrame = idleRight; // Începem cu idle pentru direcția dreapta
    }

    private void loadSprites() {
        try {
            // Încarcă doar primul frame din fiecare spritesheet de idle
            BufferedImage idleDownSheet = ImageIO.read(new File("player/Char_idle_down (2).png"));
            idleDown = idleDownSheet.getSubimage(0, 0, 16, 16); // Primul frame pentru idle jos

            BufferedImage idleUpSheet = ImageIO.read(new File("player/Char_idle_up.png"));
            idleUp = idleUpSheet.getSubimage(0, 0, 17, 16); // Primul frame pentru idle sus

            BufferedImage idleLeftSheet = ImageIO.read(new File("player/Char_idle_left.png"));
            idleLeft = idleLeftSheet.getSubimage(0, 0, 16, 16); // Primul frame pentru idle stânga

            BufferedImage idleRightSheet = ImageIO.read(new File("player/Char_idle_right.png"));
            idleRight = idleRightSheet.getSubimage(0, 0, 16, 16); // Primul frame pentru idle dreapta

            BufferedImage walkDownSheet = ImageIO.read(new File("player/Char_walk_down (2).png"));
            walkDownFrame1 = walkDownSheet.getSubimage(0, 0, 16, 16); // Primul frame (picior drept)
            walkDownFrame4 = walkDownSheet.getSubimage(48, 0, 16, 16); // Al patrulea frame (picior stâng)

            BufferedImage walkUpSheet = ImageIO.read(new File("player/Char_walk_up (1).png"));
            walkUpFrame1 = walkUpSheet.getSubimage(0, 0, 17, 16); // Primul frame (picior drept)
            walkUpFrame4 = walkUpSheet.getSubimage(48, 0, 17, 16); // Al patrulea frame (picior stâng)

            BufferedImage walkLeftSheet = ImageIO.read(new File("player/Char_walk_left.png"));
            walkLeftFrame1 = walkLeftSheet.getSubimage(0, 0, 16, 16); // Primul frame (picior drept)
            walkLeftFrame4 = walkLeftSheet.getSubimage(48, 0, 16, 16); // Al patrulea frame (picior stâng)

            BufferedImage walkRightSheet = ImageIO.read(new File("player/Char_walk_right (1).png"));
            walkRightFrame1 = walkRightSheet.getSubimage(32, 0, 17, 16); // Primul frame (picior drept)
            walkRightFrame4 = walkRightSheet.getSubimage(80, 0, 16, 16); // Al patrulea frame (picior stâng)
        } catch (IOException e) {
            System.out.println(" Nu pot încărca sprite-urile pentru player.");
            e.printStackTrace();
        }
    }

    public void moveDown() {
        y += 16; // Mișcă player-ul în jos pe grilă
        startMoving("down");
    }

    public void moveUp() {
        y -= 16; // Mișcă player-ul în sus pe grilă
        startMoving("up");
    }

    public void moveLeft() {
        x -= 16; // Mișcă player-ul în stânga pe grilă
        startMoving("left");
    }

    public void moveRight() {
        x += 16; // Mișcă player-ul în dreapta pe grilă
        startMoving("right");
    }

    private void startMoving(String direction) {
        boolean wasIdle = !isMoving; // Verificăm dacă player-ul era idle
        isMoving = true; // Setăm că player-ul se mișcă
        currentDirection = direction; // Setăm direcția curentă
        if (wasIdle) {
            // Dacă player-ul pornește din idle, setăm animația să înceapă cu picior drept
            animationPhase = 1; // Începem cu picior drept
        }
        updateAnimation(); // Actualizăm animația
    }

    private void updateAnimation() {
        long currentTime = System.currentTimeMillis();
        // Întârzierea între cadre (în ms)
        int frameDelay = 200;
        if (currentTime - lastFrameChangeTime > frameDelay) {
            if (isMoving) {
                // Alternăm între fazele animației
                switch (animationPhase) {
                    case 0: // Idle
                        setIdleFrame();
                        animationPhase = 1; // Trecem la picior drept
                        break;
                    case 1: // Picior drept
                        setWalkingFrame1();
                        animationPhase = 2; // Trecem la picior stâng
                        break;
                    case 2: // Picior stâng
                        setWalkingFrame4();
                        animationPhase = 0; // Trecem înapoi la idle
                        break;
                }
                lastFrameChangeTime = currentTime;
            } else {
                // Dacă nu se mișcă, afișăm frame-ul idle
                setIdleFrame();
            }
        }
    }

    private void setIdleFrame() {
        switch (currentDirection) {
            case "down":
                currentFrame = idleDown;
                break;
            case "up":
                currentFrame = idleUp;
                break;
            case "left":
                currentFrame = idleLeft;
                break;
            case "right":
                currentFrame = idleRight;
                break;
        }
    }

    private void setWalkingFrame1() {
        switch (currentDirection) {
            case "down":
                currentFrame = walkDownFrame1;
                break;
            case "up":
                currentFrame = walkUpFrame1;
                break;
            case "left":
                currentFrame = walkLeftFrame1;
                break;
            case "right":
                currentFrame = walkRightFrame1;
                break;
        }
    }

    private void setWalkingFrame4() {
        switch (currentDirection) {
            case "down":
                currentFrame = walkDownFrame4;
                break;
            case "up":
                currentFrame = walkUpFrame4;
                break;
            case "left":
                currentFrame = walkLeftFrame4;
                break;
            case "right":
                currentFrame = walkRightFrame4;
                break;
        }
    }

    public void stopMoving() {
        isMoving = false; // Player-ul nu mai merge
        animationPhase = 0; // Resetăm faza animației la idle
        setIdleFrame(); // Setăm frame-ul curent pe idle
    }

    public void draw(Graphics g) {
        if (currentFrame != null) {
            g.drawImage(currentFrame, x, y, 32, 32, null); // Sprite-ul este redimensionat la 32x32
        }
    }
}