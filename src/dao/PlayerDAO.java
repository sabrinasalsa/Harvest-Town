package dao;

import model.Player;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PlayerDAO implements DAO<Player> {

    @Override
    public void save(Player p) {
        String sql = "INSERT INTO players (name, money, current_day, current_hour, current_map_id, pos_x, pos_y) "
                   + "VALUES (?, ?, ?, ?, (SELECT id FROM game_maps WHERE name = ?), ?, ?) "
                   + "ON DUPLICATE KEY UPDATE money = VALUES(money), current_day = VALUES(current_day), "
                   + "current_hour = VALUES(current_hour), current_map_id = VALUES(current_map_id), "
                   + "pos_x = VALUES(pos_x), pos_y = VALUES(pos_y)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setInt(2, p.getMoney());
            ps.setInt(3, p.getDay());
            ps.setInt(4, p.getHour());
            ps.setString(5, p.getCurrentMap());
            ps.setInt(6, p.getTileX());
            ps.setInt(7, p.getTileY());
            ps.executeUpdate();
            p.setId(cariId(c, p.getName()));
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan pemain: " + e.getMessage(), e);
        }
    }

    @Override
    public Player load(int playerId) {
        return ambil("WHERE p.id = ?", ps -> ps.setInt(1, playerId));
    }

    public Player findByName(String nama) {
        return ambil("WHERE p.name = ?", ps -> ps.setString(1, nama));
    }
    public void delete(int playerId) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM players WHERE id = ?")) {
            ps.setInt(1, playerId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus pemain: " + e.getMessage(), e);
        }
    }

    public void saveUnlockedMaps(int playerId, List<String> namaMap) {
        String sql = "INSERT INTO player_maps (player_id, map_id, is_unlocked) "
                   + "VALUES (?, (SELECT id FROM game_maps WHERE name = ?), TRUE) "
                   + "ON DUPLICATE KEY UPDATE is_unlocked = TRUE";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (String nama : namaMap) {
                ps.setInt(1, playerId);
                ps.setString(2, nama);
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan map terbuka: " + e.getMessage(), e);
        }
    }

    public List<String> loadUnlockedMaps(int playerId) {
        String sql = "SELECT gm.name FROM player_maps pm JOIN game_maps gm ON gm.id = pm.map_id "
                   + "WHERE pm.player_id = ? AND pm.is_unlocked = TRUE";
        List<String> hasil = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, playerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(rs.getString(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat map terbuka: " + e.getMessage(), e);
        }
        return hasil;
    }

    private interface Pengisi { void isi(PreparedStatement ps) throws SQLException; }

    private Player ambil(String where, Pengisi pengisi) {
        String sql = "SELECT p.id, p.name, p.money, p.current_day, p.current_hour, gm.name AS map_name, "
                   + "p.pos_x, p.pos_y FROM players p JOIN game_maps gm ON gm.id = p.current_map_id " + where;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            pengisi.isi(ps);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Player p = new Player(rs.getString("name"));
                p.setId(rs.getInt("id"));
                p.setMoney(rs.getInt("money"));
                p.setDay(rs.getInt("current_day"));
                p.setHour(rs.getInt("current_hour"));
                p.setCurrentMap(rs.getString("map_name"));
                p.snapTo(rs.getInt("pos_x"), rs.getInt("pos_y"));
                return p;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat pemain: " + e.getMessage(), e);
        }
    }

    private int cariId(Connection c, String nama) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT id FROM players WHERE name = ?")) {
            ps.setString(1, nama);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
