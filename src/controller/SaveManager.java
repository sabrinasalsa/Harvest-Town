package controller;

import dao.InventoryDAO;
import dao.LandPlotDAO;
import dao.PlayerDAO;
import dao.QuestDAO;
import model.FarmSave;
import model.InventorySave;
import model.InventorySlot;
import model.LandPlot;
import model.Player;
import model.Quest;
import model.QuestSave;

import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public class SaveManager {
    public enum Status {
        BUSY, OK, ERROR
    }

    public interface Listener {
        void onStatus(Status status, String text);
    }

    public static class LoadResult {
        public final GameManager game;
        public final String error;

        LoadResult(GameManager game, String error) {
            this.game = game;
            this.error = error;
        }
    }

    private final ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "SaveManager");
        t.setDaemon(true);
        return t;
    });

    private final PlayerDAO playerDao = new PlayerDAO();
    private final InventoryDAO inventoryDao = new InventoryDAO();
    private final QuestDAO questDao = new QuestDAO();
    private final LandPlotDAO landDao = new LandPlotDAO();
    private volatile Listener listener;

    public void setListener(Listener l) {
        this.listener = l;
    }

    public void saveAsync(GameManager gm, Consumer<String> callback) {
        Player asli = gm.getPlayer();
        Player salin = new Player(asli.getName());
        salin.setId(asli.getId());
        salin.setMoney(asli.getMoney());
        salin.setDay(asli.getDay());
        salin.setHour(asli.getHour());
        salin.setCurrentMap(asli.getCurrentMap());
        salin.snapTo(asli.getTileX(), asli.getTileY());

        List<InventorySlot> isiTas = asli.getInventory().getAll();
        List<QuestSave.Entry> quest = new ArrayList<>();
        for (Quest q : gm.getQuestManager().getAllQuests()) {
            quest.add(new QuestSave.Entry(q.getId(), q.getStatus(), q.getProgress()));
        }
        List<LandPlot> lahan = gm.getFarming().snapshot();
        List<String> mapTerbuka = gm.getMapManager().getUnlockedMaps();

        emit(Status.BUSY, "Menyimpan...", null, null);

        executor.submit(() -> {
            try {
                playerDao.save(salin);
                int id = salin.getId();
                asli.setId(id);
                playerDao.saveUnlockedMaps(id, mapTerbuka);
                inventoryDao.save(new InventorySave(id, isiTas));
                questDao.save(new QuestSave(id, quest));
                landDao.save(new FarmSave(id, lahan));
                emit(Status.OK, "Tersimpan", callback, "Game tersimpan ke database.");
            } catch (RuntimeException e) {
                emit(Status.ERROR, "Gagal simpan", callback, e.getMessage());
            }
        });
    }

    public void loadAsync(String nama, Consumer<LoadResult> callback) {
        emit(Status.BUSY, "Memuat...", null, null);
        executor.submit(() -> {
            LoadResult hasil;
            try {
                hasil = muat(nama);
            } catch (RuntimeException e) {
                hasil = new LoadResult(null, e.getMessage());
            }
            final LoadResult akhir = hasil;
            emit(akhir.game != null ? Status.OK : Status.ERROR,
                    akhir.game != null ? "Dimuat" : "Gagal memuat", null, null);
            SwingUtilities.invokeLater(() -> callback.accept(akhir));
        });
    }

    private LoadResult muat(String nama) {
        Player p = playerDao.findByName(nama);
        if (p == null)
            return new LoadResult(null, "Data untuk \"" + nama + "\" tidak ditemukan.");
        int id = p.getId();

        GameManager gm = new GameManager(p, false);
        for (String m : playerDao.loadUnlockedMaps(id))
            gm.getMapManager().unlockMap(m);

        for (InventorySlot e : inventoryDao.load(id).getSlots()) {
            p.getInventory().addItem(e.getItem(), e.getQuantity());
        }
        for (QuestSave.Entry e : questDao.load(id).getEntries()) {
            gm.getQuestManager().restore(e.questId, e.status, e.progress);
        }
        FarmSave farm = landDao.load(id);
        if (!farm.getPlots().isEmpty())
            gm.getFarming().loadFrom(farm.getPlots());

        if (!gm.getMapManager().changeMap(p.getCurrentMap(), p.getTileX(), p.getTileY())) {
            gm.getMapManager().changeMap("Farm", 10, 3);
        }
        gm.setMessage("Game dimuat. Selamat datang kembali, " + p.getName() + "!");
        return new LoadResult(gm, null);
    }

    private void emit(Status status, String teks, Consumer<String> callback, String pesan) {
        SwingUtilities.invokeLater(() -> {
            Listener l = listener;
            if (l != null)
                l.onStatus(status, teks);
            if (callback != null)
                callback.accept(pesan);
        });
    }

    public void shutdown() {
        executor.shutdown();
        try {
            executor.awaitTermination(3, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
