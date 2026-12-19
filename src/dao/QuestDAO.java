package dao;

import model.QuestSave;
import model.QuestStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** DAO status quest: tabel player_quests (CRUD lengkap, PreparedStatement). */
public class QuestDAO implements DAO<QuestSave> {

    /** CREATE/UPDATE: satu baris per quest, diperbarui jika sudah ada. */
    @Override
    public void save(QuestSave data) {
        String sql = "INSERT INTO player_quests (player_id, quest_id, status, progress) VALUES (?, ?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE status = VALUES(status), progress = VALUES(progress)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (QuestSave.Entry e : data.getEntries()) {
                ps.setInt(1, data.getPlayerId());
                ps.setInt(2, e.questId);
                ps.setString(3, e.status.name());
                ps.setInt(4, e.progress);
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan quest: " + e.getMessage(), e);
        }
    }

    /** READ: status quest yang pernah disimpan pemain. */
    @Override
    public QuestSave load(int playerId) {
        String sql = "SELECT quest_id, status, progress FROM player_quests WHERE player_id = ?";
        List<QuestSave.Entry> hasil = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, playerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new QuestSave.Entry(rs.getInt("quest_id"),
                            QuestStatus.valueOf(rs.getString("status")), rs.getInt("progress")));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat quest: " + e.getMessage(), e);
        }
        return new QuestSave(playerId, hasil);
    }

    /** DELETE: reset semua quest pemain. */
    public void delete(int playerId) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM player_quests WHERE player_id = ?")) {
            ps.setInt(1, playerId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus quest: " + e.getMessage(), e);
        }
    }
}
