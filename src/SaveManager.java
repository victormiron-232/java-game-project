import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SaveManager {
    private static final String DB_URL = "jdbc:sqlite:savegame.db";

    // Salvare Nivel 1 (Player + Goblini + Inimi colectate)
    public static void saveLevel1Progress(Player player, List<Goblin> goblins, List<int[]> collectedHearts) {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            Statement stmt = conn.createStatement();
            // Creăm tabele dacă nu există
            stmt.execute("CREATE TABLE IF NOT EXISTS player (id INTEGER PRIMARY KEY, x INTEGER, y INTEGER, health INTEGER)");
            stmt.execute("CREATE TABLE IF NOT EXISTS goblin (id INTEGER PRIMARY KEY, x INTEGER, y INTEGER, health INTEGER)");
            stmt.execute("CREATE TABLE IF NOT EXISTS colectate_lvl1 (x INTEGER, y INTEGER)");

            // Ștergem datele anterioare
            stmt.execute("DELETE FROM player");
            stmt.execute("DELETE FROM goblin");
            stmt.execute("DELETE FROM colectate_lvl1");

            // Salvăm player
            PreparedStatement psPlayer = conn.prepareStatement("INSERT INTO player VALUES (?, ?, ?, ?)");
            psPlayer.setInt(1, 1);
            psPlayer.setInt(2, player.getX());
            psPlayer.setInt(3, player.getY());
            psPlayer.setInt(4, player.getHealth());
            psPlayer.executeUpdate();

            // Salvăm goblinii
            PreparedStatement psGoblin = conn.prepareStatement("INSERT INTO goblin VALUES (?, ?, ?, ?)");
            int id = 1;
            for (Goblin goblin : goblins) {
                if (!goblin.isAlive()) continue;
                psGoblin.setInt(1, id++);
                psGoblin.setInt(2, goblin.getX());
                psGoblin.setInt(3, goblin.getY());
                psGoblin.setInt(4, goblin.getHealth());
                psGoblin.executeUpdate();
            }

            // Salvăm inimile colectate
            PreparedStatement psHeart = conn.prepareStatement("INSERT INTO colectate_lvl1 VALUES (?, ?)");
            for (int[] coord : collectedHearts) {
                psHeart.setInt(1, coord[0]);
                psHeart.setInt(2, coord[1]);
                psHeart.executeUpdate();
            }

            System.out.println("Nivelul 1 salvat cu inimi colectate.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Salvare Nivel 2 (Player + Skeletoni + Inimi + Chei colectate)
    public static void saveLevel2Progress(Player player, List<Skeleton> skeletons, List<int[]> collectedHearts, List<int[]> collectedKeys) {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            Statement stmt = conn.createStatement();
            // Creăm tabelele dacă nu există
            stmt.execute("CREATE TABLE IF NOT EXISTS player_lvl2 (id INTEGER PRIMARY KEY, x INTEGER, y INTEGER, health INTEGER)");
            stmt.execute("CREATE TABLE IF NOT EXISTS skeleton (id INTEGER PRIMARY KEY, x INTEGER, y INTEGER, health INTEGER)");
            stmt.execute("CREATE TABLE IF NOT EXISTS colectate_lvl2 (tip TEXT, x INTEGER, y INTEGER)");

            // Curățăm salvările vechi
            stmt.execute("DELETE FROM player_lvl2");
            stmt.execute("DELETE FROM skeleton");
            stmt.execute("DELETE FROM colectate_lvl2");

            // Salvăm player
            PreparedStatement psPlayer = conn.prepareStatement("INSERT INTO player_lvl2 VALUES (?, ?, ?, ?)");
            psPlayer.setInt(1, 1);
            psPlayer.setInt(2, player.getX());
            psPlayer.setInt(3, player.getY());
            psPlayer.setInt(4, player.getHealth());
            psPlayer.executeUpdate();

            // Salvăm skeletonii
            PreparedStatement psSkeleton = conn.prepareStatement("INSERT INTO skeleton VALUES (?, ?, ?, ?)");
            int id = 1;
            for (Skeleton s : skeletons) {
                if (!s.isAlive()) continue;
                psSkeleton.setInt(1, id++);
                psSkeleton.setInt(2, s.getX());
                psSkeleton.setInt(3, s.getY());
                psSkeleton.setInt(4, s.getHealth());
                psSkeleton.executeUpdate();
            }

            // Salvăm inimile colectate
            PreparedStatement psHeart = conn.prepareStatement("INSERT INTO colectate_lvl2 VALUES ('heart', ?, ?)");
            for (int[] coord : collectedHearts) {
                psHeart.setInt(1, coord[0]);
                psHeart.setInt(2, coord[1]);
                psHeart.executeUpdate();
            }

            // Salvăm cheile colectate
            PreparedStatement psKey = conn.prepareStatement("INSERT INTO colectate_lvl2 VALUES ('key', ?, ?)");
            for (int[] coord : collectedKeys) {
                psKey.setInt(1, coord[0]);
                psKey.setInt(2, coord[1]);
                psKey.executeUpdate();
            }

            System.out.println("Nivelul 2 salvat cu inimi și chei.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Salvare Nivel 3 + Casă (Player + FinalBoss + Cheia de la printesă + Poziție în casă)
    public static void saveNivel3Progress(Player player, List<FinalBoss> bossList, List<int[]> collectedHeartsNivel3,
                                          boolean hasPrincessKey, boolean isInCasa, int playerXCasa, int playerYCasa) {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            Statement stmt = conn.createStatement();

            // Creăm tabelele dacă nu există
            stmt.execute("CREATE TABLE IF NOT EXISTS player_lvl3 (id INTEGER PRIMARY KEY, x INTEGER, y INTEGER, health INTEGER, in_casa INTEGER)");
            stmt.execute("CREATE TABLE IF NOT EXISTS finalboss (id INTEGER PRIMARY KEY, x INTEGER, y INTEGER, health INTEGER)");
            stmt.execute("CREATE TABLE IF NOT EXISTS colectate_lvl3 (tip TEXT, x INTEGER, y INTEGER)");
            stmt.execute("CREATE TABLE IF NOT EXISTS casa_state (id INTEGER PRIMARY KEY, x INTEGER, y INTEGER, has_key INTEGER)");

            // Ștergem datele vechi
            stmt.execute("DELETE FROM player_lvl3");
            stmt.execute("DELETE FROM finalboss");
            stmt.execute("DELETE FROM colectate_lvl3");
            stmt.execute("DELETE FROM casa_state");

            // Salvăm player
            PreparedStatement psPlayer = conn.prepareStatement("INSERT INTO player_lvl3 VALUES (?, ?, ?, ?, ?)");
            psPlayer.setInt(1, 1);
            psPlayer.setInt(2, player.getX());
            psPlayer.setInt(3, player.getY());
            psPlayer.setInt(4, player.getHealth());
            psPlayer.setInt(5, isInCasa ? 1 : 0);
            psPlayer.executeUpdate();

            // Salvăm boss-ul
            PreparedStatement psBoss = conn.prepareStatement("INSERT INTO finalboss VALUES (?, ?, ?, ?)");
            int id = 1;
            for (FinalBoss b : bossList) {
                if (!b.isAlive()) continue;
                psBoss.setInt(1, id++);
                psBoss.setInt(2, b.getX());
                psBoss.setInt(3, b.getY());
                psBoss.setInt(4, b.getHealth());
                psBoss.executeUpdate();
            }

            // Salvăm inimile colectate din HARTA 3
            PreparedStatement psHeart = conn.prepareStatement("INSERT INTO colectate_lvl3 VALUES ('heart_nivel3', ?, ?)");
            for (int[] coord : collectedHeartsNivel3) {
                psHeart.setInt(1, coord[0]);
                psHeart.setInt(2, coord[1]);
                psHeart.executeUpdate();
            }

            // Salvăm poziția din casă și cheia de la printesă
            PreparedStatement psCasa = conn.prepareStatement("INSERT INTO casa_state VALUES (?, ?, ?, ?)");
            psCasa.setInt(1, 1);
            psCasa.setInt(2, playerXCasa);
            psCasa.setInt(3, playerYCasa);
            psCasa.setInt(4, hasPrincessKey ? 1 : 0);
            psCasa.executeUpdate();

            System.out.println("Nivelul 3 + casa au fost salvate complet.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Încărcare Nivel 3 + Casă (stare completă sincronizată)
    public static Object[] loadNivel3Progress() {
        Player player = new Player();
        List<FinalBoss> bossList = new ArrayList<>();
        List<int[]> heartsNivel3 = new ArrayList<>();
        int playerXCasa = 0, playerYCasa = 0;
        boolean hasPrincessKey = false;
        boolean isInCasa = false;

        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            Statement stmt = conn.createStatement();

            // Player nivel 3
            ResultSet rsPlayer = stmt.executeQuery("SELECT x, y, health, in_casa FROM player_lvl3 WHERE id = 1");
            if (rsPlayer.next()) {
                player.setX(rsPlayer.getInt("x"));
                player.setY(rsPlayer.getInt("y"));
                player.setHealth(rsPlayer.getInt("health"));
                isInCasa = rsPlayer.getInt("in_casa") == 1;
            }

            // Boss
            ResultSet rsBoss = stmt.executeQuery("SELECT x, y, health FROM finalboss");
            while (rsBoss.next()) {
                FinalBoss boss = new FinalBoss(rsBoss.getInt("x"), rsBoss.getInt("y"));
                boss.setHealth(rsBoss.getInt("health"));
                bossList.add(boss);
            }

            // Inimi colectate din harta3
            PreparedStatement psH3 = conn.prepareStatement("SELECT x, y FROM colectate_lvl3 WHERE tip = 'heart_nivel3'");
            ResultSet rsH3 = psH3.executeQuery();
            while (rsH3.next()) {
                heartsNivel3.add(new int[]{rsH3.getInt("x"), rsH3.getInt("y")});
            }

            // Poziție în casă și cheia
            ResultSet rsCasa = stmt.executeQuery("SELECT x, y, has_key FROM casa_state WHERE id = 1");
            if (rsCasa.next()) {
                playerXCasa = rsCasa.getInt("x");
                playerYCasa = rsCasa.getInt("y");
                hasPrincessKey = rsCasa.getInt("has_key") == 1;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return new Object[]{player, bossList, heartsNivel3, hasPrincessKey, isInCasa, playerXCasa, playerYCasa};
    }

    // Încarcă player Nivel 1
    public static Player loadPlayer() {
        Player player = new Player();
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT x, y, health FROM player WHERE id = 1");
            if (rs.next()) {
                player.setX(rs.getInt("x"));
                player.setY(rs.getInt("y"));
                player.setHealth(rs.getInt("health"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return player;
    }

    // Încarcă goblini
    public static List<Goblin> loadGoblins() {
        List<Goblin> goblins = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT x, y, health FROM goblin");
            while (rs.next()) {
                Goblin goblin = new Goblin(rs.getInt("x"), rs.getInt("y"));
                goblin.setHealth(rs.getInt("health"));
                goblins.add(goblin);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return goblins;
    }

    // Încarcă player Nivel 2
    public static Player loadPlayerLevel2() {
        Player player = new Player();
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT x, y, health FROM player_lvl2 WHERE id = 1");
            if (rs.next()) {
                player.setX(rs.getInt("x"));
                player.setY(rs.getInt("y"));
                player.setHealth(rs.getInt("health"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return player;
    }

    // Încarcă skeletoni
    public static List<Skeleton> loadSkeletons() {
        List<Skeleton> skeletons = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT x, y, health FROM skeleton");
            while (rs.next()) {
                Skeleton skeleton = new Skeleton(rs.getInt("x"), rs.getInt("y"));
                skeleton.setHealth(rs.getInt("health"));
                skeletons.add(skeleton);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return skeletons;
    }

    // Încarcă obiecte colectate
    public static List<int[]> loadCollectedObjects(String tableOrType) {
        List<int[]> coords = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            PreparedStatement ps;
            if (tableOrType.equals("heart_lvl1")) {
                ps = conn.prepareStatement("SELECT x, y FROM colectate_lvl1");
            } else {
                ps = conn.prepareStatement("SELECT x, y FROM colectate_lvl2 WHERE tip = ?");
                ps.setString(1, tableOrType);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                coords.add(new int[]{rs.getInt("x"), rs.getInt("y")});
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return coords;
    }

    // Încarcă player Nivel 3
    public static Player loadPlayerLevel3() {
        Player player = new Player();
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT x, y, health FROM player_lvl3 WHERE id = 1");
            if (rs.next()) {
                player.setX(rs.getInt("x"));
                player.setY(rs.getInt("y"));
                player.setHealth(rs.getInt("health"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return player;
    }

    // Încarcă FinalBoss din nivel 3
    public static List<FinalBoss> loadFinalBosses() {
        List<FinalBoss> bosses = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT x, y, health FROM finalboss");
            while (rs.next()) {
                FinalBoss boss = new FinalBoss(rs.getInt("x"), rs.getInt("y"));
                boss.setHealth(rs.getInt("health"));
                bosses.add(boss);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bosses;
    }

    // Încarcă inimi colectate din nivel 3
    public static List<int[]> loadCollectedNivel3Hearts() {
        List<int[]> coords = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            PreparedStatement ps = conn.prepareStatement("SELECT x, y FROM colectate_lvl3 WHERE tip = 'heart_nivel3'");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                coords.add(new int[]{rs.getInt("x"), rs.getInt("y")});
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return coords;
    }

    // Încarcă starea casei (poziția playerului și cheia)
    public static Object[] loadCasaState() {
        int x = 0, y = 0;
        boolean hasKey = false;
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT x, y, has_key FROM casa_state WHERE id = 1");
            if (rs.next()) {
                x = rs.getInt("x");
                y = rs.getInt("y");
                hasKey = rs.getInt("has_key") == 1;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new Object[]{x, y, hasKey};
    }

    // Verifică salvare Nivel 1
    public static boolean hasSavedGameLevel1() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM player");
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    // Verifică salvare Nivel 2
    public static boolean hasSavedGameLevel2() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM player_lvl2");
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    // Verifică salvare Nivel 3
    public static boolean hasSavedGameLevel3() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM player_lvl3");
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    // Șterge toată salvarea
    public static void clearSavedGame() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            Statement stmt = conn.createStatement();
            stmt.execute("DELETE FROM player");
            stmt.execute("DELETE FROM goblin");
            stmt.execute("DELETE FROM player_lvl2");
            stmt.execute("DELETE FROM skeleton");
            stmt.execute("DELETE FROM colectate_lvl1");
            stmt.execute("DELETE FROM colectate_lvl2");
            stmt.execute("DELETE FROM player_lvl3");
            stmt.execute("DELETE FROM finalboss");
            stmt.execute("DELETE FROM colectate_lvl3");
            stmt.execute("DELETE FROM casa_state");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
