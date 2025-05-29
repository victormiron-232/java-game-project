import java.awt.*;
import java.util.ArrayList;

public class CollisionNivel3Casa {
    public static final ArrayList<Shape> OBSTACOLE = new ArrayList<>();

    static {
        // Obiectele din objectgroup (extrase din Tiled)
        OBSTACOLE.add(new Rectangle(2, 1, 957, 148));      // id=3
        OBSTACOLE.add(new Rectangle(3, 179, 50, 779));     // id=4
        OBSTACOLE.add(new Rectangle(62, 898, 897, 64));    // id=5
        OBSTACOLE.add(new Rectangle(938, 179, 21, 716));   // id=7
        OBSTACOLE.add(new Rectangle(61, 513, 389, 131));   // id=8
        OBSTACOLE.add(new Rectangle(583, 149, 19, 380));   // id=9
        OBSTACOLE.add(new Rectangle(576, 514, 191, 116));  // id=10
        OBSTACOLE.add(new Rectangle(833, 513, 97, 125));   // id=11
    }
}
