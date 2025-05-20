import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import javax.imageio.ImageIO;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class Game extends JPanel {
    private int tileSize = 32;
    private int[][] tileLayer = HartaNivel1.TILE_LAYER;
    private int[][] obiecteLayer = HartaNivel1.OBIECTE_LAYER;
    private HashMap<Integer, BufferedImage> tiles = new HashMap<>();
    private Player player = new Player();
    private ArrayList<Goblin> goblins = new ArrayList<>();
    private ArrayList<Heart> hearts = new ArrayList<>();
    private ArrayList<int[]> collectedHearts = new ArrayList<>(); // 🆕 Inimi colectate
    private Timer timer;
    private boolean gameOverShown = false; // 🟥 Flag care declanșează Game Over
    private GameNivel2 gameNivel2;
    private int cameraX = 0; // 👁️ Offset cameră orizontal
    private int cameraY = 0; // 👁️ Offset cameră vertical

    // 🔹 Constructor pentru joc nou
    public Game() {
        player.setMapSize(tileLayer[0].length * tileSize, tileLayer.length * tileSize);

        goblins.add(new Goblin(200, 50));
        goblins.add(new Goblin(200, 150));
        goblins.add(new Goblin(300, 200));
        goblins.add(new Goblin(400, 250));
        goblins.add(new Goblin(500, 300));

        for (Goblin goblin : goblins) {
            goblin.setPanel(this);
        }

        // 💔 Inimi (se adaugă doar cele necolectate)
        hearts.add(new Heart(280, 740));
        hearts.add(new Heart(300, 400));
        hearts.add(new Heart(600, 250));

        for (int id = 3125; id <= 3791; id++) {
            try {
                BufferedImage img = ImageIO.read(new File("tileset_tiles/tile_" + id + ".png"));
                tiles.put(id, img);
            } catch (Exception e) {
                System.out.println("Nu am găsit tile pentru ID: " + id);
            }
        }

        gameNivel2 = new GameNivel2();

        setFocusable(true);
        requestFocusInWindow();
        addKeyListener(new Keyboard(player, goblins, null, this, 32));

        // ✅ ESC → salvare progres + revenire în meniu
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    timer.stop(); // ⛔️ Înghețăm tot jocul
                    int optiune = JOptionPane.showConfirmDialog(null,
                            "Vrei să salvezi progresul jocului?",
                            "Salvare joc",
                            JOptionPane.YES_NO_OPTION);
                    if (optiune == JOptionPane.YES_OPTION) {
                        if (!player.isAlive()) player.setHealth(1); // protecție
                        SaveManager.saveLevel1Progress(player, goblins, collectedHearts);
                        SwingUtilities.invokeLater(() -> {
                            JFrame topFrame = (JFrame) SwingUtilities.getWindowAncestor(Game.this);
                            if (topFrame != null) topFrame.dispose();
                            new MainMenu();
                        });
                    } else {
                        timer.start(); // ▶️ reluăm dacă apasă NO
                    }
                }
            }
        });

        timer = new Timer(200, e -> {
            if (!gameOverShown) {
                for (Goblin goblin : goblins) goblin.update(player);
                hearts.removeIf(heart -> {
                    if (heart.getBounds().intersects(player.getBounds())) {
                        player.restoreHealth();
                        collectedHearts.add(new int[]{heart.getX(), heart.getY()});
                        return true;
                    }
                    return false;
                });

                checkLevelTransition();
                repaint();

                if (!player.isAlive()) {
                    System.out.println("🚨 GameOver triggered | HP: " + player.getHealth() + " | isAlive: " + player.isAlive());
                    gameOverShown = true;
                    timer.stop();
                    SwingUtilities.invokeLater(this::showGameOverScreen);
                }
            }
        });
        timer.start();
    }

    // 🔹 Constructor care încarcă progresul salvat
    public Game(boolean loadFromSave) {
        if (loadFromSave) {
            player = SaveManager.loadPlayer();
            goblins = new ArrayList<>(SaveManager.loadGoblins());
            collectedHearts = new ArrayList<>(SaveManager.loadCollectedObjects("heart_lvl1"));
            if (player.getHealth() <= 0) {
                System.out.println("⚠️ Player avea HP 0 în salvare. Setăm viața la 1.");
                player.setHealth(1);
            }
        } else {
            player = new Player();
            goblins = new ArrayList<>();
        }

        this.gameOverShown = false;
        player.setMapSize(tileLayer[0].length * tileSize, tileLayer.length * tileSize);

        for (Goblin goblin : goblins) {
            goblin.setPanel(this);
        }

        // 💔 Inimi (doar cele necolectate)
        hearts = new ArrayList<>();
        Heart h1 = new Heart(280, 740);
        Heart h2 = new Heart(300, 400);
        Heart h3 = new Heart(600, 250);
        if (!isCollected(h1)) hearts.add(h1);
        if (!isCollected(h2)) hearts.add(h2);
        if (!isCollected(h3)) hearts.add(h3);

        for (int id = 3125; id <= 3791; id++) {
            try {
                BufferedImage img = ImageIO.read(new File("tileset_tiles/tile_" + id + ".png"));
                tiles.put(id, img);
            } catch (Exception e) {
                System.out.println("Nu am găsit tile pentru ID: " + id);
            }
        }

        gameNivel2 = new GameNivel2();

        setFocusable(true);
        requestFocusInWindow();
        addKeyListener(new Keyboard(player, goblins, null, this, 32));

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    timer.stop();
                    int optiune = JOptionPane.showConfirmDialog(null,
                            "Vrei să salvezi progresul jocului?",
                            "Salvare joc",
                            JOptionPane.YES_NO_OPTION);
                    if (optiune == JOptionPane.YES_OPTION) {
                        if (!player.isAlive()) player.setHealth(1);
                        SaveManager.saveLevel1Progress(player, goblins, collectedHearts);
                        SwingUtilities.invokeLater(() -> {
                            JFrame topFrame = (JFrame) SwingUtilities.getWindowAncestor(Game.this);
                            if (topFrame != null) topFrame.dispose();
                            new MainMenu();
                        });
                    } else {
                        timer.start();
                    }
                }
            }
        });

        timer = new Timer(200, e -> {
            if (!gameOverShown) {
                for (Goblin goblin : goblins) goblin.update(player);
                hearts.removeIf(heart -> {
                    if (heart.getBounds().intersects(player.getBounds())) {
                        player.restoreHealth();
                        collectedHearts.add(new int[]{heart.getX(), heart.getY()});
                        return true;
                    }
                    return false;
                });

                checkLevelTransition();
                repaint();

                if (!player.isAlive()) {
                    System.out.println("🚨 GameOver triggered | HP: " + player.getHealth() + " | isAlive: " + player.isAlive());
                    gameOverShown = true;
                    timer.stop();
                    SwingUtilities.invokeLater(this::showGameOverScreen);
                }
            }
        });
        timer.start();
    }

    // 🔍 Verifică dacă o inimă a fost deja colectată
    private boolean isCollected(Heart h) {
        for (int[] coord : collectedHearts) {
            if (coord[0] == h.getX() && coord[1] == h.getY()) return true;
        }
        return false;
    }

    public void setGameOver(boolean value) {
        this.gameOverShown = value;
    }

    private void checkLevelTransition() {
        int playerX = player.getX();
        int mapWidth = tileLayer[0].length * tileSize;
        if (playerX >= mapWidth - tileSize) {
            switchToLevel2();
        }
    }

    private void switchToLevel2() {
        JFrame topFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
        if (topFrame != null) {
            topFrame.setContentPane(gameNivel2);
            gameNivel2.repaint();
            topFrame.revalidate();
            topFrame.repaint();
            addKeyListener(new Keyboard(player, null, null, gameNivel2, 32));
            gameNivel2.requestFocusInWindow();
        }
    }

    private void showGameOverScreen() {
        Window w = SwingUtilities.getWindowAncestor(this);
        if (w != null) w.dispose();
        new GameOverMenu(false);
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
            for (int x = 0; x < tileLayer[0].length; x++) {
                int id = tileLayer[y][x];
                if (tiles.containsKey(id)) {
                    g2d.drawImage(tiles.get(id), x * tileSize, y * tileSize, null);
                }
            }
        }

        for (int y = 0; y < obiecteLayer.length; y++) {
            for (int x = 0; x < obiecteLayer[0].length; x++) {
                int id = obiecteLayer[y][x];
                if (id != 0 && tiles.containsKey(id)) {
                    g2d.drawImage(tiles.get(id), x * tileSize, y * tileSize, null);
                }
            }
        }

        for (Heart heart : hearts) {
            heart.draw(g2d);
        }

        player.draw(g2d);
        for (Goblin goblin : goblins) goblin.draw(g2d);

        g2d.dispose();
    }

    public void stopGame() {
        if (timer != null) {
            timer.stop();
        }
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Harta cu Player");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Game panel = new Game();
        panel.setPreferredSize(new Dimension(960, 960));
        frame.setContentPane(panel);
        frame.pack();
        frame.setVisible(true);
    }
}
