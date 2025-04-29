
/*import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import javax.imageio.ImageIO;


// Clasa principală care extinde JPanel și se ocupă de afișarea grafică a hărții
public class Main extends JPanel {

    int tileSize = 32;   // Dimensiunea unui tile (în pixeli)

    // Matricele generate din fișierul TMX (harta creată în Tiled)
    int[][] tileLayer = Harta.TILE_LAYER;
    int[][] obiecteLayer = Harta.OBIECTE_LAYER;
    HashMap<Integer, BufferedImage> tiles = new HashMap<>();
    Player player = new Player();

    public Main() {
        // Încarcă imaginile tile din folderul tileset_tiles
        for (int id = 3125; id <= 3791; id++) {
            try {
                BufferedImage img = ImageIO.read(new File("tileset_tiles/tile_" + id + ".png"));
                tiles.put(id, img);
            } catch (Exception e) {
                System.out.println("Nu am găsit tile pentru ID: " + id);
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Desenează TILE_LAYER
        for (int y = 0; y < tileLayer.length; y++) {
            for (int x = 0; x < tileLayer[0].length; x++) {
                int id = tileLayer[y][x];
                if (tiles.containsKey(id)) {
                    g.drawImage(tiles.get(id), x * tileSize, y * tileSize, null);
                }
            }
        }

        // Desenează OBIECTE_LAYER cu imagini reale
        for (int y = 0; y < obiecteLayer.length; y++) {
            for (int x = 0; x < obiecteLayer[0].length; x++) {
                int id = obiecteLayer[y][x];
                if (id != 0 && tiles.containsKey(id)) {
                    g.drawImage(tiles.get(id), x * tileSize, y * tileSize, null);
                }
            }
        }
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Harta cu Tile-uri");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Main panel = new Main();
        panel.setPreferredSize(new Dimension(960, 960)); // dimensiunea exactă a hărții

        JScrollPane scrollPane = new JScrollPane(panel);
        frame.setContentPane(scrollPane);

        frame.pack(); // ajustează fereastra la dimensiunea conținutului
        frame.setVisible(true);
    }
}*/


import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import javax.imageio.ImageIO;

public class Main extends JPanel {

    int tileSize = 32;

    // Matricele hărții
    int[][] tileLayer = Harta.TILE_LAYER;
    int[][] obiecteLayer = Harta.OBIECTE_LAYER;

    // Tile-urile încărcate din imagine
    HashMap<Integer, BufferedImage> tiles = new HashMap<>();

    // Player-ul
    Player player = new Player();

    public Main() {
        // Încarcă tile-urile din folderul tileset_tiles
        for (int id = 3125; id <= 3791; id++) {
            try {
                BufferedImage img = ImageIO.read(new File("tileset_tiles/tile_" + id + ".png"));
                tiles.put(id, img);
            } catch (Exception e) {
                System.out.println("⚠️ Nu am găsit tile pentru ID: " + id);
            }
        }

        // Facem panel-ul focusabil ca să primească tastele
        setFocusable(true);
        requestFocusInWindow();

        // Adaugăm KeyListener
        addKeyListener(new Keyboard(player, this));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Desenează stratul de tile-uri
        for (int y = 0; y < tileLayer.length; y++) {
            for (int x = 0; x < tileLayer[0].length; x++) {
                int id = tileLayer[y][x];
                if (tiles.containsKey(id)) {
                    g.drawImage(tiles.get(id), x * tileSize, y * tileSize, null);
                }
            }
        }

        // Desenează obiectele (al doilea strat)
        for (int y = 0; y < obiecteLayer.length; y++) {
            for (int x = 0; x < obiecteLayer[0].length; x++) {
                int id = obiecteLayer[y][x];
                if (id != 0 && tiles.containsKey(id)) {
                    g.drawImage(tiles.get(id), x * tileSize, y * tileSize, null);
                }
            }
        }

        // Desenează player-ul
        player.draw(g);
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Harta cu Player");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Main panel = new Main();
        panel.setPreferredSize(new Dimension(960, 960)); // Harta 30x30 * 32px

        JScrollPane scrollPane = new JScrollPane(panel);
        frame.setContentPane(scrollPane);

        frame.pack();
        frame.setVisible(true);
    }
}



