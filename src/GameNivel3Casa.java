import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;

public class GameNivel3Casa extends JPanel {
    private int tileSize = 32;
    private int[][] tileLayer = HartaNivel3Casa.MATRICE;
    private long[][] obiecteLayer = HartaNivel3Casa.OBIECTE;
    private HashMap<Integer, BufferedImage> tiles = new HashMap<>();

    private final Player player;
    private Timer timer;

    // === Prințesa ===
    private BufferedImage princessSprite;
    private BufferedImage princessFrame;
    private final int princessX = 14 * tileSize;
    private final int princessY = 4 * tileSize;

    private int cameraX = 0;
    private int cameraY = 0;

    // Coordonatele de revenire pe hartă
    private final int returnX;
    private final int returnY;

    // === Cheia ===
    private boolean hasKey = false;
    private boolean showKeyMessage = false;
    private long keyMessageStartTime;

    // Constructor cu instanță Player și poziție (venite din GameNivel3)
    public GameNivel3Casa(Player player, int x, int y) {
        this.player = player;
        this.returnX = x;
        this.returnY = y;

        loadTiles();
        loadPrincess();

        // Poziția playerului în casă: dacă există salvare, o folosim
        if (SaveManager.hasSavedGameLevel3()) {
            Object[] salvare = SaveManager.loadNivel3Progress();
            boolean isInCasa = (boolean) salvare[4];
            int casaX = (int) salvare[5];
            int casaY = (int) salvare[6];
            if (isInCasa) {
                player.setPosition(casaX, casaY);
                player.setHealth(((Player) salvare[0]).getHealth()); // restaurăm și viața
            } else {
                player.setPosition(16 * tileSize, 26 * tileSize); // fallback default
            }
        } else {
            player.setPosition(16 * tileSize, 26 * tileSize); // poziție standard
        }

        player.setDirection("up");
        player.setMapSize(tileLayer[0].length * tileSize, tileLayer.length * tileSize);

        setPreferredSize(new Dimension(960, 960));
        setMaximumSize(new Dimension(960, 960)); // elimină margini
        setFocusable(true);
        requestFocusInWindow();

        // Tratăm tasta ESC pentru salvare + revenire la meniu
        addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ESCAPE) {
                    int opt = JOptionPane.showConfirmDialog(null, "Vrei să salvezi și să revii la meniu?", "Salvare", JOptionPane.YES_NO_OPTION);
                    if (opt == JOptionPane.YES_OPTION) {
                        java.util.ArrayList<int[]> inimiColectate = new java.util.ArrayList<>(SaveManager.loadCollectedNivel3Hearts());
                        java.util.ArrayList<FinalBoss> bossList = new java.util.ArrayList<>(SaveManager.loadFinalBosses());

                        SaveManager.saveNivel3Progress(
                                player,
                                bossList,
                                inimiColectate,
                                Player.hasKey(),
                                true,
                                player.getX(),
                                player.getY()
                        );

                        Window w = SwingUtilities.getWindowAncestor(GameNivel3Casa.this);
                        if (w != null) w.dispose();
                        new MainMenu();
                    }
                }
            }
        });

        addKeyListener(new Keyboard(player, null, null, null, this, tileSize));

        timer = new Timer(100, e -> {
            checkExit();
            repaint();
        });
        timer.start();
    }

    private void checkExit() {
        Rectangle exitRect = CollisionNivel3Casa.OBSTACOLE.get(2).getBounds();
        if (exitRect.intersects(player.getBounds())) {
            timer.stop();

            // Salvăm playerul înainte de ieșire
            player.setPosition(returnX, returnY + 2 * tileSize);

            // Creăm un nou GameNivel3 ca în MainMenu
            SwingUtilities.invokeLater(() -> {
                JFrame frame = new JFrame("Nivel 3");
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

                GameNivel3 lvl3 = new GameNivel3(player);
                lvl3.setPreferredSize(new Dimension(768, 790));
                lvl3.setMaximumSize(new Dimension(768, 790));
                lvl3.setMinimumSize(new Dimension(768, 790));

                frame.setContentPane(lvl3);
                frame.setResizable(false);
                frame.pack();
                frame.setSize(768, 790); // elimină marginile
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
                lvl3.requestFocusInWindow();

                // Închidem complet fereastra curentă
                Window old = SwingUtilities.getWindowAncestor(GameNivel3Casa.this);
                if (old != null) old.dispose();
            });
        }
    }

    private void loadTiles() {
        try {
            loadTilesFromSheet("tileset_casa_nivel3/Inside_A2.png", 1, 16, tileSize);
            loadTilesFromSheet("tileset_casa_nivel3/Inside_A4.png", 193, 16, tileSize);
            loadTilesFromSheet("tileset_casa_nivel3/Inside_B.png", 433, 16, tileSize);
            loadTilesFromSheet("tileset_casa_nivel3/Inside_C.png", 689, 16, tileSize);
            loadTilesFromSheet("tileset_casa_nivel3/castle.png", 945, 8, tileSize);
            loadTilesFromSheet("tileset_casa_nivel3/map.png", 1097, 5, tileSize);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadTilesFromSheet(String path, int startGid, int columns, int ts) throws Exception {
        BufferedImage sheet = ImageIO.read(new File(path));
        int rows = sheet.getHeight() / ts;
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < columns; x++) {
                int gid = startGid + y * columns + x;
                BufferedImage tile = sheet.getSubimage(x * ts, y * ts, ts, ts);
                tiles.put(gid, tile);
            }
        }
    }

    private void loadPrincess() {
        try {
            princessSprite = ImageIO.read(new File("printesa/$princess.png"));
            princessFrame = princessSprite.getSubimage(4, 0, 24, 72);
        } catch (Exception e) {
            System.err.println("Eroare la încărcarea sprite-ului prințesei: " + e.getMessage());
        }
    }

    public Rectangle getPrincessBounds() {
        return new Rectangle(princessX + 5, princessY + 10, 10, 10);
    }

    public boolean hasKey() { return hasKey; }

    public void pickUpKey() {
        if (!hasKey) {
            hasKey = true;
            Player.setHasKey(true);
            showKeyMessage = true;
            keyMessageStartTime = System.currentTimeMillis();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();

        int playerX = player.getX();
        int playerY = player.getY();

        int mapWidthPixels = tileLayer[0].length * tileSize;
        int mapHeightPixels = tileLayer.length * tileSize;
        int maxCameraX = Math.max(0, mapWidthPixels - getWidth());
        int maxCameraY = Math.max(0, mapHeightPixels - getHeight());

        cameraX = Math.min(maxCameraX, Math.max(0, playerX - getWidth() / 2));
        cameraY = Math.min(maxCameraY, Math.max(0, playerY - getHeight() / 2));
        g2d.translate(-cameraX, -cameraY);

        for (int y = 0; y < tileLayer.length; y++) {
            for (int x = 0; x < tileLayer[y].length; x++) {
                BufferedImage img = tiles.get(tileLayer[y][x]);
                if (img != null) g2d.drawImage(img, x * tileSize, y * tileSize, null);
            }
        }

        for (int y = 0; y < obiecteLayer.length; y++) {
            for (int x = 0; x < obiecteLayer[y].length; x++) {
                int id = (int) obiecteLayer[y][x];
                BufferedImage img = tiles.get(id);
                if (img != null) g2d.drawImage(img, x * tileSize, y * tileSize, null);
            }
        }

        if (princessFrame != null) g2d.drawImage(princessFrame, princessX, princessY, null);
        player.draw(g2d);

        if (showKeyMessage) {
            long elapsed = System.currentTimeMillis() - keyMessageStartTime;
            if (elapsed < 3000) {
                g2d.setColor(Color.YELLOW);
                g2d.setFont(new Font("Arial", Font.BOLD, 24));
                g2d.drawString("Ai luat cheia!", player.getX() - 20, player.getY() - 10);
            } else {
                showKeyMessage = false;
            }
        }

        g2d.dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Nivel 3 Casa");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            Player player = new Player();
            player.setPosition(500, 400);

            GameNivel3Casa panel = new GameNivel3Casa(player, 500, 400);
            panel.setPreferredSize(new Dimension(960, 960));
            panel.setMaximumSize(new Dimension(960, 960));

            frame.setContentPane(panel);
            frame.setResizable(false); // fix final pentru margini
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            panel.requestFocusInWindow();
        });
    }
}
