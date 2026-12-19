package dao;

import model.Transaction;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** DAO riwayat transaksi: tabel transactions (JDBC + PreparedStatement). */
public class TransactionDAO implements DAO<List<Transaction>> {

    private static final String INSERT =
        "INSERT INTO transactions (player_id, item_id, trans_type, quantity, total_price, game_day) "
      + "VALUES (?, (SELECT id FROM items WHERE name = ?), ?, ?, ?, ?)";

    /** CREATE satu transaksi. */
    public void add(Transaction t) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(INSERT)) {
            isi(ps, t);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan transaksi: " + e.getMessage(), e);
        }
    }

    /** CREATE banyak transaksi sekaligus (batch dalam satu transaksi DB). */
    @Override
    public void save(List<Transaction> daftar) {
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(INSERT)) {
                for (Transaction t : daftar) { isi(ps, t); ps.addBatch(); }
                ps.executeBatch();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan transaksi: " + e.getMessage(), e);
        }
    }

    /** READ: riwayat transaksi pemain, terbaru di atas. */
    @Override
    public List<Transaction> load(int playerId) {
        String sql = "SELECT t.id, i.name, t.trans_type, t.quantity, t.total_price, t.game_day "
                   + "FROM transactions t JOIN items i ON i.id = t.item_id "
                   + "WHERE t.player_id = ? ORDER BY t.id DESC";
        List<Transaction> hasil = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, playerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Transaction t = new Transaction(playerId, rs.getString("name"),
                            Transaction.Type.valueOf(rs.getString("trans_type")),
                            rs.getInt("quantity"), rs.getInt("total_price"), rs.getInt("game_day"));
                    t.setId(rs.getInt("id"));
                    hasil.add(t);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat transaksi: " + e.getMessage(), e);
        }
        return hasil;
    }

    /** DELETE: hapus seluruh riwayat pemain. */
    public void deleteByPlayer(int playerId) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM transactions WHERE player_id = ?")) {
            ps.setInt(1, playerId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus transaksi: " + e.getMessage(), e);
        }
    }

    private void isi(PreparedStatement ps, Transaction t) throws SQLException {
        ps.setInt(1, t.getPlayerId());
        ps.setString(2, t.getItemName());
        ps.setString(3, t.getType().name());
        ps.setInt(4, t.getQuantity());
        ps.setInt(5, t.getTotalPrice());
        ps.setInt(6, t.getGameDay());
    }
}
