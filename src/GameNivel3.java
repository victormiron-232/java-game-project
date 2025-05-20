import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.io.IOException;
import java.util.Map;
import java.util.HashMap;
import javax.imageio.ImageIO;

public class GameNivel3 extends JPanel {
    private static final int TILE_SIZE = 25;
    private final int[][] teren;
    private final int[][] obiecte;
    private final Map<Integer, BufferedImage> tiles = new HashMap<>();
    private final Player player;
    private boolean switchedToCasa = false;
    private int cameraX = 0; // 👁️ cameră orizontală
    private int cameraY = 0; // 👁️ cameră verticală

    // ✅ Constructor NOU – primește instanța de Player (fără poziție)
    public GameNivel3(Player player) {
        teren = HartaNivel3.MATRICE;
        obiecte = new int[HartaNivel3.OBIECTE.length][HartaNivel3.OBIECTE[0].length];
        for (int y = 0; y < HartaNivel3.OBIECTE.length; y++) {
            for (int x = 0; x < HartaNivel3.OBIECTE[y].length; x++) {
                obiecte[y][x] = (int) HartaNivel3.OBIECTE[y][x];
            }
        }

        Map<Integer, String> tileMap = new HashMap<>();
        tileMap.put(1, "tree.png");
        tileMap.put(2, "tile_grass.png");
        tileMap.put(3, "tile_pavement.png");
        tileMap.put(4, "tile_dirt.png");
        tileMap.put(5, "wall.png");
        tileMap.put(6, "gate.png");
        tileMap.put(7, "barel.png");
        tileMap.put(8, "crate.png");
        tileMap.put(9, "tree2.png");
        tileMap.put(10, "house2.png");
        tileMap.put(11, "house3.png");
        tileMap.put(12, "house.png");

        for (Map.Entry<Integer, String> entry : tileMap.entrySet()) {
            String path = "/tileset_nivel3/" + entry.getValue();
            try (InputStream is = getClass().getResourceAsStream(path)) {
                if (is == null) {
                    System.err.println("[WARN] Nu am găsit resursa: " + path);
                    continue;
                }
                BufferedImage img = ImageIO.read(is);
                if (img != null) {
                    tiles.put(entry.getKey(), img);
                }
            } catch (IOException e) {
                System.err.println("[ERR] Eroare la încărcare " + path + ": " + e.getMessage());
            }
        }

        this.player = player;
        player.setDirection("down"); // ✅ direcție naturală după ieșirea din casă
        player.setMapSize(teren[0].length * TILE_SIZE, teren.length * TILE_SIZE); // ✅ limitare mișcare

        setPreferredSize(new Dimension(750, 750));
        setFocusable(true);
        requestFocusInWindow();
        addKeyListener(new Keyboard(player, null, null, this, TILE_SIZE));

        Timer timer = new Timer(100, e -> {
            checkTransition();
            repaint();
        });
        timer.start();
    }

    // ✅ Constructor implicit – doar pentru începutul nivelului
    public GameNivel3() {
        this(new Player());
        player.setPosition(0 * TILE_SIZE, 6 * TILE_SIZE); // poziție inițială doar la început
    }

    private void checkTransition() {
        if (switchedToCasa) return;

        int px = player.getX() / TILE_SIZE;
        int py = player.getY() / TILE_SIZE;

        if (px >= 0 && px < obiecte[0].length && py >= 0 && py < obiecte.length) {
            int tile = obiecte[py][px];
            if (tile == 10) { // tile-ul casei
                switchedToCasa = true;
                int xRev = player.getX();
                int yRev = player.getY();

                JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(this);
                if (frame != null) {
                    GameNivel3Casa casa = new GameNivel3Casa(player, xRev, yRev); // ✅ trimitem player și coordonatele
                    casa.setPreferredSize(new Dimension(960, 960));
                    frame.setContentPane(casa);
                    frame.pack();
                    frame.setLocationRelativeTo(null);
                    frame.revalidate();
                    frame.repaint();
                    casa.requestFocusInWindow();
                }
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g.create();
        int playerX = player.getX();
        int playerY = player.getY();

        // 🧭 Cameră centrată pe player, dar limitată la dimensiunile hărții
        int mapWidthPixels = teren[0].length * TILE_SIZE;
        int mapHeightPixels = teren.length * TILE_SIZE;
        int maxCameraX = Math.max(0, mapWidthPixels - getWidth());
        int maxCameraY = Math.max(0, mapHeightPixels - getHeight());

        cameraX = Math.min(maxCameraX, Math.max(0, playerX - getWidth() / 2));
        cameraY = Math.min(maxCameraY, Math.max(0, playerY - getHeight() / 2));
        g2d.translate(-cameraX, -cameraY);

        for (int y = 0; y < teren.length; y++) {
            for (int x = 0; x < teren[y].length; x++) {
                BufferedImage img = tiles.get(teren[y][x]);
                if (img != null) {
                    g2d.drawImage(img, x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE, null);
                }
            }
        }

        for (int y = 0; y < obiecte.length; y++) {
            for (int x = 0; x < obiecte[y].length; x++) {
                BufferedImage img = tiles.get(obiecte[y][x]);
                if (img != null) {
                    int offsetY = Math.max(0, img.getHeight() - TILE_SIZE);
                    g2d.drawImage(img, x * TILE_SIZE, y * TILE_SIZE - offsetY, null);
                }
            }
        }

        player.draw(g2d);
        g2d.dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Nivel 3");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            GameNivel3 panel = new GameNivel3();
            panel.setPreferredSize(new Dimension(768, 790));
            frame.setContentPane(panel);
            frame.setSize(768, 790);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            panel.requestFocusInWindow();
        });
    }
}
