package HartaLvl1;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import javax.imageio.ImageIO;

// Clasa principală care extinde JPanel și se ocupă de afișarea grafică a hărții
public class MainHarta1 extends JPanel {

    int tileSize = 32;   // Dimensiunea unui tile (în pixeli)

    // Matricele generate din fișierul TMX (harta creată în Tiled)
    int[][] tileLayer = Harta1.TILE_LAYER;
    int[][] obiecteLayer = Harta1.OBIECTE_LAYER;
    HashMap<Integer, BufferedImage> tiles = new HashMap<>();

    public MainHarta1() {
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

        MainHarta1 panel = new MainHarta1();
        panel.setPreferredSize(new Dimension(960, 960)); // dimensiunea exactă a hărții

        JScrollPane scrollPane = new JScrollPane(panel);
        frame.setContentPane(scrollPane);

        frame.pack(); // ajustează fereastra la dimensiunea conținutului
        frame.setVisible(true);
    }
}
