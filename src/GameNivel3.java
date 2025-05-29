import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import javax.imageio.ImageIO;

public class GameNivel3 extends JPanel {
    private static final int TILE_SIZE = 25;
    private final int[][] teren;
    private final int[][] obiecte;
    private final Map<Integer, BufferedImage> tiles = new HashMap<>();

    private final Player player;
    private FinalBoss boss;
    private ArrayList<Heart> hearts = new ArrayList<>();
    private boolean switchedToCasa = false;
    private boolean gameOverShown = false;

    private boolean showLockedMessage = false;
    private long messageStartTime;

    private final int gateTileX = 15;
    private final int gateTileY = 21;

    private int cameraX = 0;
    private int cameraY = 0;

    private Timer timer; // timer devine atribut

    // Constructor NOU – primește instanța de Player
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
                if (is == null) continue;
                BufferedImage img = ImageIO.read(is);
                if (img != null) {
                    tiles.put(entry.getKey(), img);
                }
            } catch (IOException e) {
                System.err.println("Eroare: " + path + " - " + e.getMessage());
            }
        }

        this.player = player;
        player.setDirection("down");
        player.setMapSize(teren[0].length * TILE_SIZE, teren.length * TILE_SIZE);

        if (SaveManager.hasSavedGameLevel3()) {
            Object[] salvare = SaveManager.loadNivel3Progress();
            Player p = (Player) salvare[0];
            ArrayList<FinalBoss> bossList = (ArrayList<FinalBoss>) salvare[1];
            ArrayList<int[]> collected = (ArrayList<int[]>) salvare[2];

            if (p != null) {
                player.setX(p.getX());
                player.setY(p.getY());
                player.setHealth(p.getHealth());
            }

            if (!bossList.isEmpty()) {
                boss = bossList.get(0);
            } else {
                boss = new FinalBoss(2 * TILE_SIZE, 26 * TILE_SIZE);
            }

            hearts.clear();
            Heart[] toate = {
                    new Heart(500, 700),
                    new Heart(500, 650),
                    new Heart(550, 700)
            };
            for (Heart h : toate) {
                boolean gasita = false;
                for (int[] c : collected) {
                    if (h.getX() == c[0] && h.getY() == c[1]) {
                        gasita = true;
                        break;
                    }
                }
                if (!gasita) hearts.add(h);
            }

        } else {
            boss = new FinalBoss(2 * TILE_SIZE, 26 * TILE_SIZE);
            hearts.add(new Heart(500, 700));
            hearts.add(new Heart(500, 650));
            hearts.add(new Heart(550, 700));
        }

        setPreferredSize(new Dimension(768, 790));
        setMaximumSize(new Dimension(768, 790));
        setFocusable(true);
        requestFocusInWindow();

        addKeyListener(new Keyboard(player, null, null, boss, this, TILE_SIZE) {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                super.keyPressed(e);
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ESCAPE) {
                    if (timer != null) timer.stop(); // Oprim imediat bossul

                    int opt = JOptionPane.showConfirmDialog(null, "Vrei să salvezi și să revii la meniu?", "Salvare", JOptionPane.YES_NO_OPTION);
                    if (opt == JOptionPane.YES_OPTION) {
                        ArrayList<int[]> colectate = new ArrayList<>();
                        Heart[] toate = {
                                new Heart(500, 700),
                                new Heart(500, 650),
                                new Heart(550, 700)
                        };
                        for (Heart hTotala : toate) {
                            boolean incaExista = false;
                            for (Heart hRamasa : hearts) {
                                if (hTotala.getX() == hRamasa.getX() && hTotala.getY() == hRamasa.getY()) {
                                    incaExista = true;
                                    break;
                                }
                            }
                            if (!incaExista) {
                                colectate.add(new int[]{hTotala.getX(), hTotala.getY()});
                            }
                        }

                        ArrayList<FinalBoss> bossList = new ArrayList<>();
                        bossList.add(boss);

                        SaveManager.saveNivel3Progress(
                                player,
                                bossList,
                                colectate,
                                Player.hasKey(),
                                false,
                                0,
                                0
                        );
                        Window w = SwingUtilities.getWindowAncestor(GameNivel3.this);
                        if (w != null) w.dispose();
                        new MainMenu();
                    } else {
                        if (timer != null) timer.start(); // Reluăm dacă a dat NO
                    }
                }
            }
        });

        timer = new Timer(100, e -> {
            if (gameOverShown) return;

            boss.update(player);
            checkTransition();

            hearts.removeIf(h -> {
                if (h.getBounds().intersects(player.getBounds())) {
                    player.restoreHealth();
                    return true;
                }
                return false;
            });

            if (!player.isAlive()) {
                triggerGameOver();
                return;
            }

            if (!boss.isAlive()) {
                triggerVictory();
                return;
            }

            repaint();
        });
        timer.start();
    }

    public GameNivel3() {
        this(new Player());
        player.setPosition(0 * TILE_SIZE, 6 * TILE_SIZE);
    }

    private void checkTransition() {
        if (switchedToCasa) return;

        int px = player.getX() / TILE_SIZE;
        int py = player.getY() / TILE_SIZE;

        if (px >= 0 && px < obiecte[0].length && py >= 0 && py < obiecte.length) {
            int tile = obiecte[py][px];
            if (tile == 10) {
                switchedToCasa = true;
                int xRev = player.getX();
                int yRev = player.getY();

                JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(this);
                if (frame != null) {
                    GameNivel3Casa casa = new GameNivel3Casa(player, xRev, yRev);
                    casa.setPreferredSize(new Dimension(960, 960));
                    casa.setMaximumSize(new Dimension(960, 960));
                    frame.setContentPane(casa);
                    frame.setResizable(false);
                    frame.pack();
                    frame.setLocationRelativeTo(null);
                    frame.revalidate();
                    frame.repaint();
                    casa.requestFocusInWindow();
                }
            }
        }
    }

    private void triggerGameOver() {
        gameOverShown = true;
        if (timer != null) timer.stop(); // oprim timerul la Game Over
        Window w = SwingUtilities.getWindowAncestor(this);
        if (w != null) w.dispose();
        new GameOverMenu(false, true);
    }

    private void triggerVictory() {
        gameOverShown = true;
        if (timer != null) timer.stop(); // oprim timerul la Victorie
        Window w = SwingUtilities.getWindowAncestor(this);
        if (w != null) w.dispose();
        new VictoryMenu();
    }

    public boolean shouldBlockMovement(int nextTileX, int nextTileY) {
        return nextTileX == gateTileX && nextTileY == gateTileY && !Player.hasKey();
    }

    public void showGateMessage() {
        showLockedMessage = true;
        messageStartTime = System.currentTimeMillis();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();

        int playerX = player.getX();
        int playerY = player.getY();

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

        for (Heart heart : hearts) heart.draw(g2d);
        player.draw(g2d);
        boss.draw(g2d);

        if (showLockedMessage) {
            long elapsed = System.currentTimeMillis() - messageStartTime;
            if (elapsed < 2500) {
                g2d.setColor(Color.BLACK);
                g2d.fillRect(250, 20, 330, 30);
                g2d.setColor(Color.YELLOW);
                g2d.setFont(new Font("Arial", Font.BOLD, 16));
                g2d.drawString("Poarta este încuiată! Ai nevoie de o cheie!", 260, 40);
            } else {
                showLockedMessage = false;
            }
        }

        g2d.dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Nivel 3");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            GameNivel3 panel = new GameNivel3();
            panel.setPreferredSize(new Dimension(768, 790));
            panel.setMaximumSize(new Dimension(768, 790));
            frame.setContentPane(panel);
            frame.setResizable(false);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            panel.requestFocusInWindow();
        });
    }
}
