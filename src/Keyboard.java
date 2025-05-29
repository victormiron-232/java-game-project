import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import javax.swing.*;

public class Keyboard implements KeyListener {
    private final Player player;
    private final ArrayList<Goblin> goblins;
    private final ArrayList<Skeleton> skeletons;
    private final FinalBoss boss;
    private final JPanel panel;
    private final int tileSize;
    private static final int ATTACK_DAMAGE = 1;

    public Keyboard(Player player,
                    ArrayList<Goblin> goblins,
                    ArrayList<Skeleton> skeletons,
                    FinalBoss boss,
                    JPanel panel,
                    int tileSize) {
        this.player = player;
        this.goblins = goblins;
        this.skeletons = skeletons;
        this.boss = boss;
        this.panel = panel;
        this.tileSize = tileSize;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        // --- Attack logic (unchanged) ---
        if (key == KeyEvent.VK_SPACE) {
            player.startAttack();
            Rectangle attackZone = new Rectangle(
                    player.getX() - tileSize/2,
                    player.getY() - tileSize/2,
                    tileSize*2,
                    tileSize*2
            );
            if (goblins != null) {
                for (Goblin g : goblins) {
                    if (g.isAlive() && g.getBounds().intersects(attackZone)) {
                        g.takeDamage(ATTACK_DAMAGE);
                    }
                }
            }
            if (skeletons != null) {
                for (Skeleton s : skeletons) {
                    if (s.isAlive() && s.getBounds().intersects(attackZone)) {
                        s.takeDamage(ATTACK_DAMAGE);
                    }
                }
            }
            if (boss != null && boss.isAlive() && boss.getBounds().intersects(attackZone)) {
                boss.takeDamage(ATTACK_DAMAGE);
            }
            panel.repaint();
            return;
        }

        // --- Movement intent ---
        int dirX = 0, dirY = 0;
        if (key == KeyEvent.VK_W) dirY = -1;
        else if (key == KeyEvent.VK_S) dirY = +1;
        else if (key == KeyEvent.VK_A) dirX = -1;
        else if (key == KeyEvent.VK_D) dirX = +1;
        else return;

        // compute the box we’d move into
        Rectangle2D nextBox = new Rectangle2D.Double(
                player.getX() + dirX*tileSize,
                player.getY() + dirY*tileSize,
                tileSize,
                tileSize
        );

        // --- GameNivel3Casa: Coliziune cu prințesa ---
        if (panel instanceof GameNivel3Casa) {
            GameNivel3Casa casa = (GameNivel3Casa) panel;
            Rectangle princessBounds = casa.getPrincessBounds();

            Rectangle nextRect = new Rectangle(
                    (int) nextBox.getX(),
                    (int) nextBox.getY(),
                    tileSize,
                    tileSize
            );

            if (nextRect.intersects(princessBounds)) {
                casa.pickUpKey();
                return;
            }

            // Ieșire din casă
            Shape exitRect = CollisionNivel3Casa.OBSTACOLE.get(2);
            if (exitRect.intersects(nextBox)) {
                SwingUtilities.invokeLater(() -> {
                    JFrame window = (JFrame) SwingUtilities.getWindowAncestor(panel);
                    if (window != null) {
                        GameNivel3 lvl3 = new GameNivel3();
                        JScrollPane scroll = new JScrollPane(lvl3);
                        window.setContentPane(scroll);
                        window.pack();
                        window.setLocationRelativeTo(null);
                        lvl3.requestFocusInWindow();
                    }
                });
                return;
            }
        }

        boolean canMove = true;

        // --- NIVEL 1 --- (coliziuni pe poligoane)
        if (panel instanceof Game) {
            Rectangle2D nextBoxNivel1 = new Rectangle2D.Double(
                    player.getX() + dirX * tileSize,
                    player.getY() + dirY * tileSize,
                    tileSize, tileSize
            );
            for (Shape s : CollisionNivel1.OBSTACOLE) {
                if (s.intersects(nextBox)) {
                    canMove = false;
                    break;
                }
            }
        }

        // --- Level 2 tile‐based collision (unchanged) ---
        if (panel instanceof GameNivel2) {
            GameNivel2 g2 = (GameNivel2) panel;
            int nextTileX = (int) (nextBox.getX() / tileSize);
            int nextTileY = (int) (nextBox.getY() / tileSize);
            if (nextTileY < 0 || nextTileY >= HartaNivel2.MATRICE.length
                    || nextTileX < 0 || nextTileX >= HartaNivel2.MATRICE[0].length) {
                canMove = false;
            } else {
                int t = HartaNivel2.MATRICE[nextTileY][nextTileX];
                if (t == 2 || (t == 6 && !g2.hasKey())) {
                    canMove = false;
                }
            }
        }

        // --- GameNivel3 cu poarta blocată pe tile ---
        if (panel instanceof GameNivel3 g3) {
            int nextTileX = (int) (nextBox.getX() / tileSize);
            int nextTileY = (int) (nextBox.getY() / tileSize);

            if (g3.shouldBlockMovement(nextTileX, nextTileY)) {
                g3.showGateMessage();
                return;
            }

            for (Shape s : CollisionNivel3.OBSTACOLE) {
                if (s.intersects(nextBox)) {
                    canMove = false;
                    break;
                }
            }
        }

        // --- Level 3 Casa blocking (unchanged) ---
        if (panel instanceof GameNivel3Casa) {
            for (Shape s : CollisionNivel3Casa.OBSTACOLE) {
                if (s.intersects(nextBox)) {
                    canMove = false;
                    break;
                }
            }
        }

        // --- Goblin collision (unchanged) ---
        if (canMove && goblins != null) {
            Rectangle nb = new Rectangle(
                    (int) nextBox.getX(),
                    (int) nextBox.getY(),
                    tileSize, tileSize
            );
            for (Goblin g : goblins) {
                if (g.isAlive() && g.getBounds().intersects(nb)) {
                    canMove = false;
                    break;
                }
            }
        }

        // --- Skeleton collision (unchanged) ---
        if (canMove && skeletons != null) {
            Rectangle nb = new Rectangle(
                    (int) nextBox.getX(),
                    (int) nextBox.getY(),
                    tileSize, tileSize
            );
            for (Skeleton s : skeletons) {
                if (s.isAlive() && s.getBounds().intersects(nb)) {
                    canMove = false;
                    break;
                }
            }
        }

        // --- Boss ---
        if (canMove && boss != null && boss.isAlive()) {
            Rectangle nb = new Rectangle(
                    (int) nextBox.getX(),
                    (int) nextBox.getY(),
                    tileSize,
                    tileSize
            );
            if (nb.intersects(boss.getBounds())) {
                canMove = false;
            }
        }

        // --- Finally move if allowed ---
        if (canMove) {
            if (dirX < 0) player.moveLeft();
            else if (dirX > 0) player.moveRight();
            else if (dirY < 0) player.moveUp();
            else if (dirY > 0) player.moveDown();
        }
        panel.repaint();
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            player.stopAttack();
        }
        panel.repaint();
    }

    @Override
    public void keyTyped(KeyEvent e) { }
}
