import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class GameOverMenu extends JFrame {
    public GameOverMenu(boolean diedInLevel2, boolean diedInLevel3) {
        setTitle("Game Over");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        BufferedImage backgroundImage;
        try {
            backgroundImage = ImageIO.read(new File("PozaMeniu/meniu.jpeg"));
        } catch (IOException e) {
            throw new RuntimeException("Nu pot incarca imaginea de fundal!", e);
        }

        JPanel backgroundPanel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), null);
            }
        };
        backgroundPanel.setLayout(new GridBagLayout());
        backgroundPanel.setOpaque(false);

        JPanel panel = new JPanel(new GridLayout(3, 1, 20, 20));
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(300, 250));

        JLabel title = new JLabel("Game Over", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 36));
        title.setForeground(Color.WHITE);

        JButton newGameButton = createStyledButton("New Game");
        newGameButton.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(() -> {
                JFrame frame;
                if (diedInLevel3) {
                    frame = new JFrame("Nivel 3");
                    GameNivel3 lvl3 = new GameNivel3();
                    lvl3.setPreferredSize(new Dimension(750, 750));
                    frame.setContentPane(lvl3);
                } else if (diedInLevel2) {
                    frame = new JFrame("Nivel 2");
                    GameNivel2 lvl2 = new GameNivel2();
                    lvl2.setPreferredSize(new Dimension(960, 960));
                    frame.setContentPane(lvl2);
                } else {
                    frame = new JFrame("Legenda lui Arthur - Joc");
                    Game gamePanel = new Game();
                    gamePanel.setPreferredSize(new Dimension(960, 960));
                    frame.setContentPane(gamePanel);
                }

                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.pack();
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
            });
        });

        JButton exitButton = createStyledButton("Exit Game");
        exitButton.addActionListener(e -> System.exit(0));

        panel.add(title);
        panel.add(newGameButton);
        panel.add(exitButton);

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
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setForeground(Color.YELLOW);
                button.setBorder(BorderFactory.createLineBorder(Color.ORANGE, 2));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setForeground(Color.WHITE);
                button.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
            }
        });
        return button;
    }
}
