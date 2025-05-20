import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SaveManager {
    private static final String DB_URL = "jdbc:sqlite:savegame.db";

    // 🔹 Salvare Nivel 1 (Player + Goblini + Inimi colectate)
    public static void saveLevel1Progress(Player player, List<Goblin> goblins, List<int[]> collectedHearts) {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            Statement stmt = conn.createStatement();
            // 🧱 Creăm tabele dacă nu există
            stmt.execute("CREATE TABLE IF NOT EXISTS player (id INTEGER PRIMARY KEY, x INTEGER, y INTEGER, health INTEGER)");
            stmt.execute("CREATE TABLE IF NOT EXISTS goblin (id INTEGER PRIMARY KEY, x INTEGER, y INTEGER, health INTEGER)");
            stmt.execute("CREATE TABLE IF NOT EXISTS colectate_lvl1 (x INTEGER, y INTEGER)");

            // 🧹 Ștergem datele anterioare
            stmt.execute("DELETE FROM player");
            stmt.execute("DELETE FROM goblin");
            stmt.execute("DELETE FROM colectate_lvl1");

            // 💾 Salvăm player
            PreparedStatement psPlayer = conn.prepareStatement("INSERT INTO player VALUES (?, ?, ?, ?)");
            psPlayer.setInt(1, 1);
            psPlayer.setInt(2, player.getX());
            psPlayer.setInt(3, player.getY());
            psPlayer.setInt(4, player.getHealth());
            psPlayer.executeUpdate();

            // 💾 Salvăm goblinii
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

            // 💾 Salvăm inimile colectate
            PreparedStatement psHeart = conn.prepareStatement("INSERT INTO colectate_lvl1 VALUES (?, ?)");
            for (int[] coord : collectedHearts) {
                psHeart.setInt(1, coord[0]);
                psHeart.setInt(2, coord[1]);
                psHeart.executeUpdate();
            }

            System.out.println("✅ Nivelul 1 salvat cu inimi colectate.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 🔹 Salvare Nivel 2 (Player + Skeletoni + Inimi + Chei colectate)
    public static void saveLevel2Progress(Player player, List<Skeleton> skeletons, List<int[]> collectedHearts, List<int[]> collectedKeys) {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            Statement stmt = conn.createStatement();
            // 🧱 Creăm tabelele dacă nu există
            stmt.execute("CREATE TABLE IF NOT EXISTS player_lvl2 (id INTEGER PRIMARY KEY, x INTEGER, y INTEGER, health INTEGER)");
            stmt.execute("CREATE TABLE IF NOT EXISTS skeleton (id INTEGER PRIMARY KEY, x INTEGER, y INTEGER, health INTEGER)");
            stmt.execute("CREATE TABLE IF NOT EXISTS colectate_lvl2 (tip TEXT, x INTEGER, y INTEGER)");

            // 🧹 Curățăm salvările vechi
            stmt.execute("DELETE FROM player_lvl2");
            stmt.execute("DELETE FROM skeleton");
            stmt.execute("DELETE FROM colectate_lvl2");

            // 💾 Salvăm player
            PreparedStatement psPlayer = conn.prepareStatement("INSERT INTO player_lvl2 VALUES (?, ?, ?, ?)");
            psPlayer.setInt(1, 1);
            psPlayer.setInt(2, player.getX());
            psPlayer.setInt(3, player.getY());
            psPlayer.setInt(4, player.getHealth());
            psPlayer.executeUpdate();

            // 💾 Salvăm skeletonii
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

            // 💾 Salvăm inimile colectate
            PreparedStatement psHeart = conn.prepareStatement("INSERT INTO colectate_lvl2 VALUES ('heart', ?, ?)");
            for (int[] coord : collectedHearts) {
                psHeart.setInt(1, coord[0]);
                psHeart.setInt(2, coord[1]);
                psHeart.executeUpdate();
            }

            // 💾 Salvăm cheile colectate
            PreparedStatement psKey = conn.prepareStatement("INSERT INTO colectate_lvl2 VALUES ('key', ?, ?)");
            for (int[] coord : collectedKeys) {
                psKey.setInt(1, coord[0]);
                psKey.setInt(2, coord[1]);
                psKey.executeUpdate();
            }

            System.out.println("✅ Nivelul 2 salvat cu inimi și chei.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 🔍 Verifică salvare Nivel 1
    public static boolean hasSavedGameLevel1() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM player");
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    // 🔍 Verifică salvare Nivel 2
    public static boolean hasSavedGameLevel2() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM player_lvl2");
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    // 🔁 Încarcă player Nivel 1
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

    // 🔁 Încarcă goblini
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

    // 🔁 Încarcă player Nivel 2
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

    // 🔁 Încarcă skeletoni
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

    // 🔁 Încarcă obiecte colectate
    // 🔸 pentru Nivel 1: apel cu "heart_lvl1"
    // 🔸 pentru Nivel 2: apel cu tip ("heart" / "key") din tabelul colectate_lvl2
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

    // 🧹 Șterge toată salvarea
    public static void clearSavedGame() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            Statement stmt = conn.createStatement();
            stmt.execute("CREATE TABLE IF NOT EXISTS colectate_lvl1 (x INTEGER, y INTEGER)");
            stmt.execute("DELETE FROM player");
            stmt.execute("DELETE FROM goblin");
            stmt.execute("DELETE FROM player_lvl2");
            stmt.execute("DELETE FROM skeleton");
            stmt.execute("DELETE FROM colectate_lvl1");
            stmt.execute("DELETE FROM colectate_lvl2");
            System.out.println("🧹 Salvarea complet ștearsă.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
