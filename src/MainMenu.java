import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class MainMenu extends JFrame {
    public MainMenu() {
        setTitle("Legenda lui Arthur - Main Menu");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Centrare fereastră

        // Încărcăm imaginea de fundal
        final BufferedImage backgroundImage;
        try {
            backgroundImage = ImageIO.read(new File("PozaMeniu/meniu.jpeg")); // Imaginea de fundal
        } catch (IOException e) {
            throw new RuntimeException("Nu pot incarca imaginea de fundal!", e);
        }

        // Panou personalizat pentru fundal
        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), null);
            }
        };

        backgroundPanel.setLayout(new GridBagLayout()); // Centrare conținut
        backgroundPanel.setOpaque(false);

        // Panoul care conține butoanele
        JPanel panel = new JPanel(new GridLayout(4, 1, 20, 20));
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(300, 300));

        // Titlul jocului
        JLabel title = new JLabel("Legenda lui Arthur", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 32));
        title.setForeground(Color.WHITE);

        // Buton "New Game"
        JButton startButton = createStyledButton("New Game");
        startButton.addActionListener(e -> startGame());

        // Buton "Continue Game"
        JButton continueButton = createStyledButton("Continue Game");
        continueButton.addActionListener(e -> {
            // Încercăm să continuăm jocul de la nivelul 3
            if (SaveManager.hasSavedGameLevel3()) {
                dispose();
                Object[] data = SaveManager.loadNivel3Progress();
                Player player = (Player) data[0];
                boolean isInCasa = (boolean) data[4];
                int xCasa = (int) data[5];
                int yCasa = (int) data[6];

                JFrame frame = new JFrame("Nivel 3");
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setLayout(null); // oprim layout-ul pentru dimensiune fixă

                if (isInCasa) {
                    GameNivel3Casa casa = new GameNivel3Casa(player, xCasa, yCasa);
                    casa.setBounds(0, 0, 960, 960);
                    frame.setContentPane(casa);
                    frame.setSize(960, 960);
                } else {
                    GameNivel3 harta = new GameNivel3(player);
                    harta.setBounds(0, 0, 768, 790);
                    frame.setContentPane(harta);
                    frame.setSize(768, 790);
                }

                frame.setResizable(false); // elimină marginile albe
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
            }
            // Dacă nu avem salvare pentru nivelul 3, încercăm nivelul 2
            else if (SaveManager.hasSavedGameLevel2()) {
                dispose();
                JFrame frame = new JFrame("Nivel 2");
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setLayout(null);
                GameNivel2 game2 = new GameNivel2(true); // Constructor cu salvare
                game2.setGameOver(false); // Resetăm gameOver la revenire
                game2.setBounds(0, 0, 960, 960);
                frame.setContentPane(game2);
                frame.setSize(960, 960);
                frame.setResizable(false);
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
            }
            // Dacă nu avem salvare pentru nivelul 2, încercăm nivelul 1
            else if (SaveManager.hasSavedGameLevel1()) {
                dispose();
                JFrame frame = new JFrame("Nivel 1");
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setLayout(null);
                Game game1 = new Game(true); // Constructor cu salvare
                game1.setGameOver(false); // Resetăm gameOver la revenire
                game1.setBounds(0, 0, 960, 960);
                frame.setContentPane(game1);
                frame.setSize(960, 960);
                frame.setResizable(false);
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
            }
            // Nicio salvare găsită
            else {
                JOptionPane.showMessageDialog(this, "Nu există joc salvat.");
            }
        });

        // Buton "Exit Game"
        JButton exitButton = createStyledButton("Exit Game");
        exitButton.addActionListener(e -> System.exit(0));

        // Adăugăm componentele în panou
        panel.add(title);
        panel.add(startButton);
        panel.add(continueButton);
        panel.add(exitButton);

        // Adăugăm panoul cu butoane în centrul panoului de fundal
        backgroundPanel.add(panel);
        setContentPane(backgroundPanel);
        setVisible(true);
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 20));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(0, 0, 0, 150));
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));

        // Efecte vizuale la hover
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setForeground(Color.YELLOW);
                button.setBorder(BorderFactory.createLineBorder(Color.ORANGE, 2));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setForeground(Color.WHITE);
                button.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
            }
        });
        return button;
    }

    private void startGame() {
        SaveManager.clearSavedGame(); // Ștergem orice salvare existentă

        // Închidem ferestrele jocului deschise anterior
        Window[] windows = Window.getWindows();
        for (Window w : windows) {
            if (w instanceof JFrame frame && frame.getContentPane() instanceof Game gamePanel) {
                gamePanel.stopGame(); // Oprește timer-ul
                frame.dispose();
            }
        }

        // Deschidem joc nou de la nivelul 1
        dispose();
        JFrame frame = new JFrame("Harta cu Player");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(null);
        Game panel = new Game(); // Joc nou
        panel.setBounds(0, 0, 960, 960);
        frame.setContentPane(panel);
        frame.setSize(960, 960);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainMenu::new);
    }
}
