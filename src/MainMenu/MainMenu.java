package MainMenu;
import HartaLvl1.MainHarta1;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

public class MainMenu extends JFrame {

    public MainMenu() {
        setTitle("Legenda lui Arthur - Main Menu");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Incarcam imaginea de fundal
        final BufferedImage backgroundImage;
        try {
            backgroundImage = ImageIO.read(new File("src/img/sword2.png")); // imagine din package Img
        } catch (IOException e) {
            throw new RuntimeException("Nu pot încărca imaginea de fundal!", e);
        }

        // Panou personalizat pt fundal
        JPanel backgroundPanel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), null);
            }
        };
        backgroundPanel.setLayout(new GridBagLayout());
        backgroundPanel.setOpaque(false);

        // Panou pt conținutul UI
        JPanel panel = new JPanel(new GridLayout(4, 1, 20, 20));
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(300, 300));

        // Titlu
        JLabel title = new JLabel("Legenda lui Arthur", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 32));
        title.setForeground(Color.WHITE);

        // Buton New Game
        JButton startButton = createStyledButton("New Game");
        startButton.addActionListener(e -> {
            saveProgress(1);
            startGame(1); // înlocuit startLevel
        });

        // Buton Continue Game
        JButton continueButton = createStyledButton("Continue Game");
        continueButton.addActionListener(e -> continueGame());

        // Buton Exit Game
        JButton exitButton = createStyledButton("Exit Game");
        exitButton.addActionListener(e -> System.exit(0));

        // Adăugare componente
        panel.add(title);
        panel.add(startButton);
        panel.add(continueButton);
        panel.add(exitButton);

        backgroundPanel.add(panel);
        setContentPane(backgroundPanel);
        setVisible(true);
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 20));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(0, 0, 0, 150)); // fundal semitransparent
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));

        // Efect hover
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                button.setForeground(Color.YELLOW);
                button.setBorder(BorderFactory.createLineBorder(Color.ORANGE, 2));
            }

            public void mouseExited(MouseEvent evt) {
                button.setForeground(Color.WHITE);
                button.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
            }
        });

        return button;
    }

    // ADAUGAT: Metoda corectă pentru a porni harta reală
    private void startGame(int level) {
        dispose(); // Închidem meniul principal

        JFrame frame = new JFrame("Harta cu Tile-uri");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        MainHarta1 panel = new MainHarta1(); // clasa care desenează harta
        panel.setPreferredSize(new Dimension(960, 960));

        JScrollPane scrollPane = new JScrollPane(panel);
        frame.setContentPane(scrollPane);

        frame.pack();
        frame.setVisible(true);
    }

    private void continueGame() {
        int level = loadProgress();
        if (level > 0) {
            startGame(level);
        } else {
            JOptionPane.showMessageDialog(this, "No saved game found.");
        }
    }

    private void saveProgress(int level) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("progress.txt"))) {
            writer.write(String.valueOf(level));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private int loadProgress() {
        try (BufferedReader reader = new BufferedReader(new FileReader("progress.txt"))) {
            return Integer.parseInt(reader.readLine());
        } catch (IOException | NumberFormatException e) {
            return 0;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainMenu::new);
    }
}
