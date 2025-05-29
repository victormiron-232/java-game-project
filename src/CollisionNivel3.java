import java.awt.*;
import java.util.ArrayList;

public class CollisionNivel3 {
    public static final ArrayList<Shape> OBSTACOLE = new ArrayList<>();
    //public static final Rectangle POARTA = new Rectangle(375, 547, 50, 54);

    static {
        // --- RECTANGLES din objectgroup ---
        OBSTACOLE.add(new Rectangle(238, 129, 93, (int)53.5));
        OBSTACOLE.add(new Rectangle(430, 145, 48, (int)62.3333));
        OBSTACOLE.add(new Rectangle((int)109.667, 375, (int)39.3333, (int)61.6667));
        OBSTACOLE.add(new Rectangle((int)584.333, (int)446.667, (int)38.3333, (int)63.3333));
        OBSTACOLE.add(new Rectangle((int)632.667, 275, (int)43.3333, (int)66.6667));
        OBSTACOLE.add(new Rectangle(606, 7, 77, 81));
        OBSTACOLE.add(new Rectangle(39, 55, 89, 45));
        OBSTACOLE.add(new Rectangle((int)707.37, (int)196.943, (int)20.1848, (int)21.9602));
        OBSTACOLE.add(new Rectangle((int)358.037, (int)189.609, (int)20.1848, (int)17.4739));
        OBSTACOLE.add(new Rectangle((int)258.703, (int)47.6093, (int)20.1848, (int)21.9602));
        OBSTACOLE.add(new Rectangle((int)132.703, (int)22.276, (int)20.1848, (int)21.9602));
        OBSTACOLE.add(new Rectangle((int)132.703, (int)114.276, (int)20.1848, (int)16.954));
        OBSTACOLE.add(new Rectangle((int)7.37004, (int)114.943, (int)20.1848, (int)18.4605));
        OBSTACOLE.add(new Rectangle((int)206.703, (int)189.609, (int)20.1848, (int)17.4606));
        OBSTACOLE.add(new Rectangle((int)32.0367, (int)596.276, (int)20.1848, (int)21.9602));
        OBSTACOLE.add(new Rectangle((int)157.37, (int)597.609, (int)20.1848, (int)21.9602));
        OBSTACOLE.add(new Rectangle((int)282.703, (int)598.276, (int)20.1848, (int)21.9602));
        OBSTACOLE.add(new Rectangle((int)508.037, (int)598.276, (int)20.1848, (int)21.9602));
        OBSTACOLE.add(new Rectangle((int)608.037, (int)597.609, (int)20.1848, (int)21.9602));
        OBSTACOLE.add(new Rectangle((int)708.703, (int)596.943, (int)20.1848, (int)21.9602));
        OBSTACOLE.add(new Rectangle((int)482.703, (int)447.609, (int)20.1848, (int)21.9602));
        OBSTACOLE.add(new Rectangle(6, (int)547.333, 368, (int)50.6667));
        OBSTACOLE.add(new Rectangle((int)425.333, (int)546.667, (int)324.667, 52));

        // --- RECTANGLES fără width/height definite explicit în tiled, adăugăm 20x20 implicit ---
        OBSTACOLE.add(new Rectangle((int)289.333, (int)374.333, 20, 20));
        OBSTACOLE.add(new Rectangle((int)89.6667, (int)300.667, 20, 20));
        OBSTACOLE.add(new Rectangle((int)189.333, (int)455.333, 20, 20));
        OBSTACOLE.add(new Rectangle((int)489.333, (int)305.667, 20, 20));
        OBSTACOLE.add(new Rectangle(513, 74, 20, 20));
        OBSTACOLE.add(new Rectangle((int)564.667, (int)205.167, 20, 20));
        OBSTACOLE.add(new Rectangle((int)538.667, (int)538.667, 20, 20));
        // OBSTACOLE.add(POARTA);
    }
}
