import HartaLvl1.MainHarta1;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;


public class Keyboard implements KeyListener {

    private final Player player; // Referință la player
    private final MainHarta1 panel; // Referință la panel

    public Keyboard(Player player, MainHarta1 main) {
        this.player = player;
        this.panel = main; // Corectăm referința către panel
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        // Gestionăm mișcarea în funcție de tasta apăsată
        if (key == KeyEvent.VK_S) { // Mișcare în jos
            player.moveDown();
        } else if (key == KeyEvent.VK_W) { // Mișcare în sus
            player.moveUp();
        } else if (key == KeyEvent.VK_A) { // Mișcare în stânga
            player.moveLeft();
        } else if (key == KeyEvent.VK_D) { // Mișcare în dreapta
            player.moveRight();
        }

        panel.repaint(); // Redesenăm panel-ul pentru a reflecta mișcarea
    }

    @Override
    public void keyReleased(KeyEvent e) {
        // Nu facem nimic când tasta este eliberată
    }

    @Override
    public void keyTyped(KeyEvent e) {
        // Nu este folosit în acest caz
    }
}