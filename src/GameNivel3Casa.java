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
    private final int princessX = 14 * tileSize;  // poziție: tile (14, 4)
    private final int princessY = 4 * tileSize;

    private int cameraX = 0; // 👁️ cameră orizontală
    private int cameraY = 0; // 👁️ cameră verticală

    // ✅ Coordonatele de revenire pe hartă
    private final int returnX;
    private final int returnY;

    // ✅ Constructor cu instanță Player și poziție (venite din GameNivel3)
    public GameNivel3Casa(Player player, int x, int y) {
        this.player = player;  // 🔁 Refolosim instanța existentă de player
        this.returnX = x;
        this.returnY = y;

        loadTiles();     // încarcă tilesetul interior
        loadPrincess();  // încarcă sprite-ul prințesei

        // ✅ Setăm poziția în interiorul casei (aproape de ușă)
        player.setPosition(16 * tileSize, 26 * tileSize);
        player.setDirection("up"); // în mod natural, față spre ușă

        // ✅ Limităm deplasarea la dimensiunile hărții din interior
        player.setMapSize(tileLayer[0].length * tileSize, tileLayer.length * tileSize);

        setFocusable(true);
        addKeyListener(new Keyboard(player, null, null, this, tileSize));
        setPreferredSize(new Dimension(960, 960));

        timer = new Timer(100, e -> {
            checkExit(); // verificăm dacă a ieșit din casă
            repaint();
        });
        timer.start();
    }

    // ✅ Revenire la hartă cu aceeași instanță Player
    private void checkExit() {
        // presupunem că OBSTACOLE.get(2) este zona de ieșire (ușa)
        Rectangle exitRect = CollisionNivel3Casa.OBSTACOLE.get(2).getBounds();
        if (exitRect.intersects(player.getBounds())) {
            timer.stop();

            SwingUtilities.invokeLater(() -> {
                JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(this);
                if (frame != null) {
                    frame.getContentPane().removeAll();

                    // ✅ repoziționare corectă sub casă
                    player.setPosition(returnX, returnY + 2 * tileSize);
                    GameNivel3 lvl3 = new GameNivel3(player);
                    lvl3.setPreferredSize(new Dimension(768, 790));
                    lvl3.setFocusable(true);
                    lvl3.requestFocusInWindow();

                    frame.setContentPane(lvl3);
                    frame.pack();
                    frame.setLocationRelativeTo(null);
                    frame.revalidate();
                    frame.repaint();
                }
            });
        }
    }

    // === Încărcare tiles din fișiere ===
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

    // === Încarcă sprite-ul prințesei ===
    private void loadPrincess() {
        try {
            princessSprite = ImageIO.read(new File("printesa/$princess.png"));
            princessFrame = princessSprite.getSubimage(4, 0, 24, 72); // frame 24x72
        } catch (Exception e) {
            System.err.println("Eroare la încărcarea sprite-ului prințesei: " + e.getMessage());
        }
    }

    // === Redesenare ecran ===
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g.create();
        int playerX = player.getX();
        int playerY = player.getY();

        // 🧭 Cameră centrată pe player, dar limitată la dimensiunea hărții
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

        // === Desenează prințesa ===
        if (princessFrame != null) {
            g2d.drawImage(princessFrame, princessX, princessY, null);
        }

        // === Desenează player-ul ===
        player.draw(g2d);
        g2d.dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Nivel 3 Casa");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            Player player = new Player();
            player.setPosition(500, 400); // test: poziție fictivă în afara casei

            GameNivel3Casa panel = new GameNivel3Casa(player, 500, 400);
            panel.setPreferredSize(new Dimension(960, 960));
            frame.setContentPane(panel);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            panel.requestFocusInWindow();
        });
    }
}
