package dao;

import model.FarmSave;
import model.LandPlot;
import model.Tanaman;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LandPlotDAO implements DAO<FarmSave> {

    @Override
    public void save(FarmSave data) {
        String hapus = "DELETE FROM land_plots WHERE player_id = ?";  
        String sqlPlot = "INSERT INTO land_plots (player_id, plot_x, plot_y) VALUES (?, ?, ?)";
        String sqlCrop = "INSERT INTO planted_crops (plot_id, crop_type, days_grown, is_watered, is_ready, planted_day) "
                       + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement psDel = c.prepareStatement(hapus);
                 PreparedStatement psPlot = c.prepareStatement(sqlPlot, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement psCrop = c.prepareStatement(sqlCrop)) {

                psDel.setInt(1, data.getPlayerId());
                psDel.executeUpdate();

                for (LandPlot p : data.getPlots()) {
                    psPlot.setInt(1, data.getPlayerId());
                    psPlot.setInt(2, p.getX());
                    psPlot.setInt(3, p.getY());
                    psPlot.executeUpdate();

                    if (!p.isEmpty()) {
                        int plotId;
                        try (ResultSet keys = psPlot.getGeneratedKeys()) {
                            keys.next();
                            plotId = keys.getInt(1);
                        }
                        Tanaman t = p.getCrop();
                        psCrop.setInt(1, plotId);
                        psCrop.setString(2, t.getType());
                        psCrop.setInt(3, t.getDaysGrown());
                        psCrop.setBoolean(4, t.isWatered());
                        psCrop.setBoolean(5, t.isReady());
                        psCrop.setInt(6, t.getPlantedDay());
                        psCrop.executeUpdate();
                    }
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan lahan: " + e.getMessage(), e);
        }
    }

    @Override
    public FarmSave load(int playerId) {
        String sql = "SELECT lp.plot_x, lp.plot_y, pc.crop_type, pc.days_grown, pc.is_watered, "
                   + "pc.is_ready, pc.planted_day "
                   + "FROM land_plots lp LEFT JOIN planted_crops pc ON pc.plot_id = lp.id "
                   + "WHERE lp.player_id = ?";
        List<LandPlot> hasil = new ArrayList<>();

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, playerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LandPlot plot = new LandPlot(rs.getInt("plot_x"), rs.getInt("plot_y"));
                    String jenis = rs.getString("crop_type");
                    if (jenis != null) {
                        Tanaman t = Tanaman.create(jenis, rs.getInt("planted_day"));
                        t.restore(rs.getInt("days_grown"), rs.getBoolean("is_watered"), rs.getBoolean("is_ready"));
                        plot.plant(t);
                    }
                    hasil.add(plot);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat lahan: " + e.getMessage(), e);
        }
        return new FarmSave(playerId, hasil);
    }

    public void delete(int playerId) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM land_plots WHERE player_id = ?")) {
            ps.setInt(1, playerId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus lahan: " + e.getMessage(), e);
        }
    }
}
