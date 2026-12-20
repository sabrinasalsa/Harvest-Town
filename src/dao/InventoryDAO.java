package dao;

import model.InventorySave;
import model.InventorySlot;
import model.Item;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InventoryDAO implements DAO<InventorySave> {

    @Override
    public void save(InventorySave data) {
        String sql = "INSERT INTO inventory (player_id, item_id, quantity) "
                   + "VALUES (?, (SELECT id FROM items WHERE name = ?), ?)";
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement del = c.prepareStatement("DELETE FROM inventory WHERE player_id = ?");
                 PreparedStatement ins = c.prepareStatement(sql)) {
                del.setInt(1, data.getPlayerId());
                del.executeUpdate();

                for (InventorySlot slot : data.getSlots()) {
                    ins.setInt(1, data.getPlayerId());
                    ins.setString(2, slot.getItem().getName());
                    ins.setInt(3, slot.getQuantity());
                    ins.addBatch();
                }
                ins.executeBatch();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan inventori: " + e.getMessage(), e);
        }
    }

    @Override
    public InventorySave load(int playerId) {
        String sql = "SELECT i.name, inv.quantity FROM inventory inv "
                   + "JOIN items i ON i.id = inv.item_id WHERE inv.player_id = ? ORDER BY i.id";
        List<InventorySlot> isi = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, playerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) isi.add(new InventorySlot(new Item(rs.getString(1)), rs.getInt(2)));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat inventori: " + e.getMessage(), e);
        }
        return new InventorySave(playerId, isi);
    }

    public void delete(int playerId) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM inventory WHERE player_id = ?")) {
            ps.setInt(1, playerId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus inventori: " + e.getMessage(), e);
        }
    }
}
