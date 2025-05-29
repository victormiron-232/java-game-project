import java.awt.*;
import java.util.ArrayList;

public class CollisionNivel1 {
    public static final ArrayList<Shape> OBSTACOLE = new ArrayList<>();

    static {
        // Poligon de la obiectul id=2
        OBSTACOLE.add(new Polygon(
                new int[]{531, 682, 681, 831, 831, 561, 528},
                new int[]{402, 402, 375, 378, 268, 268, 295},
                7
        ));

        // Poligon de la obiectul id=3
        OBSTACOLE.add(new Polygon(
                new int[]{429, 653, 654, 1111, 1085, 1184, 1185, 362, 362, 424},
                new int[]{112, 111, 52, 56, 107, 110, -4, -2, 50, 58},
                10
        ));

        // Dreptunghiuri
        OBSTACOLE.add(new Rectangle(1, 194, 91, 61));      // id=4
        OBSTACOLE.add(new Rectangle(161, 196, 24, 183));   // id=5
        OBSTACOLE.add(new Rectangle(36, 5, 51, 39));       // id=6
        OBSTACOLE.add(new Rectangle(94, 3, 65, 51));       // id=7
        OBSTACOLE.add(new Rectangle(95, 138, 58, 473));    // id=8
        OBSTACOLE.add(new Rectangle(290, 327, 57, 44));    // id=10
        OBSTACOLE.add(new Rectangle(839, 138, 49, 269));   // id=16
        OBSTACOLE.add(new Rectangle(885, 69, 74, 89));     // id=18
        OBSTACOLE.add(new Rectangle(650, 114, 43, 87));    // id=19

        // Poligon id=9
        OBSTACOLE.add(new Polygon(
                new int[]{293, 294, 348, 350, 406, 408},
                new int[]{134, 162, 163, 246, 250, 134},
                6
        ));

        // Poligon id=14
        OBSTACOLE.add(new Polygon(
                new int[]{252, 253, 630, 630, 705, 720, 720, 818, 818, 172},
                new int[]{708, 781, 779, 839, 839, 840, 771, 772, 906, 908},
                10
        ));

        // Poligon id=15
        OBSTACOLE.add(new Polygon(
                new int[]{833, 834, 715, 716, 839, 839, 889, 890, 890, 961, 960},
                new int[]{765, 693, 692, 642, 642, 491, 492, 636, 651, 651, 763},
                11
        ));

        // Poligon id=17
        OBSTACOLE.add(new Polygon(
                new int[]{173, 437, 437, 631, 627, 178, 160, 160},
                new int[]{616, 615, 649, 647, 693, 698, 698, 613},
                8
        ));
    }
}
