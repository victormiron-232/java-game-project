import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class GameOverMenu extends JFrame {
    public GameOverMenu(boolean diedInLevel2) {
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
                if (diedInLevel2) {
                    // repornește nivelul 2
                    JFrame frame = new JFrame("Nivel 2");
                    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                    GameNivel2 lvl2 = new GameNivel2();
                    lvl2.setPreferredSize(new Dimension(960, 960));
                    frame.setContentPane(new JScrollPane(lvl2));
                    frame.pack();
                    frame.setLocationRelativeTo(null);
                    frame.setVisible(true);
                    lvl2.requestFocusInWindow();
                } else {
                    // repornește nivelul 1
                    JFrame frame = new JFrame("Legenda lui Arthur - Joc");
                    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                    Game gamePanel = new Game();
                    gamePanel.setPreferredSize(new Dimension(960, 960));
                    frame.setContentPane(new JScrollPane(gamePanel));
                    frame.pack();
                    frame.setLocationRelativeTo(null);
                    frame.setVisible(true);
                    gamePanel.requestFocusInWindow();
                }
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
