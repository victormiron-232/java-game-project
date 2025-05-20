import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import javax.imageio.ImageIO;

public class GameNivel2 extends JPanel {
    private int tileSize = 32;
    private int[][] tileLayer = HartaNivel2.MATRICE;
    private long[][] obiecteLayer;
    private HashMap<Integer, BufferedImage> tiles = new HashMap<>();
    private Player player;
    private ArrayList<Heart> hearts;
    private ArrayList<Key> keys;
    private ArrayList<Skeleton> skeletons;

    // 🔁 Coordonate salvate
    private List<int[]> collectedHeartsCoords = new ArrayList<>();
    private List<int[]> collectedKeysCoords = new ArrayList<>();

    private int keysCollected = 0;
    private Timer timer;
    private boolean gameOverShown = false; // 🟥 Flag pentru declanșare Game Over
    private int cameraX = 0;
    private int cameraY = 0;

    // 🔑 Cheie colectabilă
    private static class Key {
        int x, y;
        Key(int tileX, int tileY, int tileSize) {
            this.x = tileX * tileSize;
            this.y = tileY * tileSize;
        }
        Rectangle getBounds() { return new Rectangle(x, y, 32, 32); }
        void draw(Graphics g, BufferedImage img) { g.drawImage(img, x, y, 32, 32, null); }
        int[] getCoord() { return new int[]{x, y}; }
    }

    // 🔹 Constructor pentru joc nou
    public GameNivel2() {
        init(false);
    }

    // 🔹 Constructor pentru joc din salvare
    public GameNivel2(boolean loadFromSave) {
        init(loadFromSave);
    }

    // 🔁 Inițializare comună
    private void init(boolean loadFromSave) {
        this.gameOverShown = false;

        // Clonăm obiecteLayer
        long[][] src = HartaNivel2.OBIECTE;
        obiecteLayer = new long[src.length][];
        for (int y = 0; y < src.length; y++) {
            obiecteLayer[y] = src[y].clone();
        }

        // 🟢 Încărcare din salvare sau joc nou
        if (loadFromSave) {
            player = SaveManager.loadPlayerLevel2();
            skeletons = new ArrayList<>(SaveManager.loadSkeletons());
            collectedHeartsCoords = SaveManager.loadCollectedObjects("heart");
            collectedKeysCoords = SaveManager.loadCollectedObjects("key");
            keysCollected = collectedKeysCoords.size(); // ✅ restaurăm numărul de chei
            if (player.getHealth() <= 0) {
                System.out.println("⚠️ Player avea HP 0 în salvare. Corectăm la 1.");
                player.setHealth(1);
            }
        } else {
            player = new Player();
            player.setPosition(1 * tileSize, 2 * tileSize);
            skeletons = new ArrayList<>();
            skeletons.add(new Skeleton(5 * tileSize, 6 * tileSize));
            skeletons.add(new Skeleton(8 * tileSize, 8 * tileSize));
            skeletons.add(new Skeleton(8 * tileSize, 26 * tileSize));
            skeletons.add(new Skeleton(10 * tileSize, 26 * tileSize));
            skeletons.add(new Skeleton(16 * tileSize, 11 * tileSize));
            skeletons.add(new Skeleton(28 * tileSize, 5 * tileSize));
            skeletons.add(new Skeleton(28 * tileSize, 18 * tileSize));
            skeletons.add(new Skeleton(23 * tileSize, 22 * tileSize));
        }

        player.setMapSize(tileLayer[0].length * tileSize, tileLayer.length * tileSize);

        // ❤️ Inimi
        hearts = new ArrayList<>();
        int[][] heartCoords = {
                {140, 450}, {360, 650}, {620, 200}, {650, 650}
        };
        for (int[] coord : heartCoords) {
            boolean colectata = collectedHeartsCoords.stream().anyMatch(h -> h[0] == coord[0] && h[1] == coord[1]);
            if (!colectata) hearts.add(new Heart(coord[0], coord[1]));
        }

        // 🗝️ Chei
        keys = new ArrayList<>();
        for (int y = 0; y < obiecteLayer.length; y++) {
            for (int x = 0; x < obiecteLayer[y].length; x++) {
                if (obiecteLayer[y][x] == 5) {
                    Key k = new Key(x, y, tileSize);
                    int[] kc = k.getCoord();
                    boolean colectata = collectedKeysCoords.stream().anyMatch(c -> c[0] == kc[0] && c[1] == kc[1]);
                    if (!colectata) keys.add(k);
                    obiecteLayer[y][x] = 0;
                }
            }
        }

        // 🧱 Tiles
        try {
            BufferedImage sheet = ImageIO.read(new File("tileset_nivel2/default_tiles_x.png"));
            int cols = sheet.getWidth() / tileSize;
            int rows = sheet.getHeight() / tileSize;
            for (int y = 0; y < rows; y++) {
                for (int x = 0; x < cols; x++) {
                    int id = y * cols + x + 1;
                    tiles.put(id, sheet.getSubimage(x * tileSize, y * tileSize, tileSize, tileSize));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 🎮 Tastatură
        setFocusable(true);
        addKeyListener(new Keyboard(player, null, skeletons, this, 32));

        // 💾 ESC = Salvare și revenire la meniu
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    timer.stop();
                    int opt = JOptionPane.showConfirmDialog(null,
                            "Vrei să salvezi progresul jocului?",
                            "Salvare joc", JOptionPane.YES_NO_OPTION);
                    if (opt == JOptionPane.YES_OPTION) {
                        if (!player.isAlive()) player.setHealth(1);
                        SaveManager.saveLevel2Progress(player, skeletons, collectedHeartsCoords, collectedKeysCoords);
                        SwingUtilities.invokeLater(() -> {
                            JFrame top = (JFrame) SwingUtilities.getWindowAncestor(GameNivel2.this);
                            if (top != null) top.dispose();
                            new MainMenu();
                        });
                    } else {
                        timer.start();
                    }
                }
            }
        });

        // 🔄 Timer logic joc
        timer = new Timer(100, evt -> {
            if (gameOverShown) return;

            for (Skeleton s : skeletons) s.update(player);

            // ❤️ Coliziune cu inimi
            hearts.removeIf(h -> {
                if (h.getBounds().intersects(player.getBounds())) {
                    player.restoreHealth();
                    collectedHeartsCoords.add(new int[]{h.getX(), h.getY()});
                    return true;
                }
                return false;
            });

            // 🗝️ Coliziune cu chei
            keys.removeIf(k -> {
                if (k.getBounds().intersects(player.getBounds())) {
                    keysCollected++;
                    collectedKeysCoords.add(k.getCoord());
                    return true;
                }
                return false;
            });

            int px = player.getX() / tileSize;
            int py = player.getY() / tileSize;

            // ☠️ Tile Game Over
            if (px >= 0 && py >= 0 &&
                    py < obiecteLayer.length && px < obiecteLayer[0].length &&
                    obiecteLayer[py][px] == 3) {
                triggerGameOver();
                return;
            }

            // ⏭️ Trecere la Nivel 3
            if (px >= 0 && py >= 0 &&
                    py < tileLayer.length && px < tileLayer[0].length &&
                    tileLayer[py][px] == 4) {
                switchToNivel3();
                return;
            }

            // 💀 Player mort
            if (!player.isAlive()) {
                triggerGameOver();
                return;
            }

            repaint();
        });
        timer.start();
    }

    public void setGameOver(boolean value) {
        this.gameOverShown = value;
    }

    private void switchToNivel3() {
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(this);
        if (frame != null) {
            GameNivel3 nivel3 = new GameNivel3();
            nivel3.setPreferredSize(new Dimension(750, 750));
            frame.setContentPane(nivel3);
            frame.pack();
            frame.setLocationRelativeTo(null);
            nivel3.requestFocusInWindow();
        }
        timer.stop();
    }

    private void triggerGameOver() {
        System.out.println("🚨 GameOver triggered | HP: " + player.getHealth() + " | isAlive: " + player.isAlive());
        gameOverShown = true;
        timer.stop();
        Window w = SwingUtilities.getWindowAncestor(this);
        if (w != null) w.dispose();
        new GameOverMenu(true);
    }

    public boolean hasKey() {
        return keysCollected > 0;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();

        int playerX = player.getX();
        int playerY = player.getY();

        int mapWidth = tileLayer[0].length * tileSize;
        int mapHeight = tileLayer.length * tileSize;
        int maxX = Math.max(0, mapWidth - getWidth());
        int maxY = Math.max(0, mapHeight - getHeight());

        cameraX = Math.min(maxX, Math.max(0, playerX - getWidth() / 2));
        cameraY = Math.min(maxY, Math.max(0, playerY - getHeight() / 2));
        g2d.translate(-cameraX, -cameraY);

        for (int y = 0; y < tileLayer.length; y++) {
            for (int x = 0; x < tileLayer[y].length; x++) {
                BufferedImage img = tiles.get(tileLayer[y][x]);
                if (img != null) g2d.drawImage(img, x * tileSize, y * tileSize, null);
            }
        }

        for (int y = 0; y < obiecteLayer.length; y++) {
            for (int x = 0; x < obiecteLayer[y].length; x++) {
                long raw = obiecteLayer[y][x];
                if (raw != 0) {
                    BufferedImage img = tiles.get((int) raw);
                    if (img != null) g2d.drawImage(img, x * tileSize, y * tileSize, null);
                }
            }
        }

        for (Heart h : hearts) h.draw(g2d);
        BufferedImage keyImg = tiles.get(5);
        for (Key k : keys) k.draw(g2d, keyImg);
        for (Skeleton s : skeletons) s.draw(g2d);
        player.draw(g2d);

        // 🌫️ FOG of WAR
        Graphics2D gFog = (Graphics2D) g.create();
        int cx = player.getX() - cameraX + tileSize / 2;
        int cy = player.getY() - cameraY + tileSize / 2;
        int radius = 5 * tileSize;

        float[] dist = {0.0f, 1.0f};
        Color[] colors = {new Color(0, 0, 0, 0), new Color(0, 0, 0, 200)};
        RadialGradientPaint paint = new RadialGradientPaint(
                new Point(cx, cy), radius, dist, colors, MultipleGradientPaint.CycleMethod.NO_CYCLE);
        gFog.setPaint(paint);
        gFog.fillRect(0, 0, getWidth(), getHeight());

        gFog.dispose();
        g2d.dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Nivel 2");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            GameNivel2 p = new GameNivel2();
            p.setPreferredSize(new Dimension(960, 960));
            f.setContentPane(p);
            f.pack();
            f.setLocationRelativeTo(null);
            f.setVisible(true);
            p.requestFocusInWindow();
        });
    }
}
