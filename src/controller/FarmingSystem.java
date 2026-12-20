package controller;

import model.Item;
import model.LandPlot;
import model.Player;
import model.Tanaman;

import java.util.ArrayList;
import java.util.List;

public class FarmingSystem {
    private final List<LandPlot> plots = new ArrayList<>();

    public FarmingSystem(List<int[]> soilTiles) {
        for (int[] t : soilTiles) plots.add(new LandPlot(t[0], t[1]));
    }

    public synchronized LandPlot getPlot(int x, int y) {
        for (LandPlot p : plots) if (p.getX() == x && p.getY() == y) return p;
        return null;
    }

    public synchronized String plantCrop(Player player, int x, int y, String jenis) {
        LandPlot plot = getPlot(x, y);
        if (plot == null) return "Di sini bukan lahan.";
        if (!plot.isEmpty()) return "Petak ini sudah ditanami.";

        Tanaman baru = Tanaman.create(jenis, player.getDay());
        Item benih = new Item(baru.getSeedName());
        if (!player.getInventory().removeItem(benih, 1)) {
            return "Benih habis: " + baru.getSeedName();
        }
        plot.plant(baru);
        return baru.getCropName() + " ditanam. Jangan lupa disiram!";
    }

    public synchronized String waterCrop(int x, int y) {
        LandPlot plot = getPlot(x, y);
        if (plot == null || plot.isEmpty()) return "Tidak ada tanaman untuk disiram.";
        Tanaman t = plot.getCrop();
        if (t.isReady()) return "Tanaman sudah siap panen.";
        if (t.isWatered()) return "Tanaman sudah disiram hari ini.";
        t.siram();
        return t.getCropName() + " disiram.";
    }

    /** Memanen tanaman yang matang. Return tanaman yang dipanen, atau null jika belum bisa. */
    public synchronized Tanaman harvestCrop(int x, int y) {
        LandPlot plot = getPlot(x, y);
        if (plot == null || plot.isEmpty() || !plot.getCrop().siapPanen()) return null;
        Tanaman t = plot.getCrop();
        plot.clear();
        return t;
    }

    public synchronized void advanceDay() {
        for (LandPlot plot : plots) {
            if (!plot.isEmpty()) plot.getCrop().tumbuh();
        }
    }

    public synchronized List<LandPlot> getPlots() { return plots; }

    public synchronized List<LandPlot> snapshot() {
        List<LandPlot> hasil = new ArrayList<>();
        for (LandPlot p : plots) {
            LandPlot c = new LandPlot(p.getX(), p.getY());
            if (!p.isEmpty()) c.plant(p.getCrop().copy());
            hasil.add(c);
        }
        return hasil;
    }

    public synchronized void loadFrom(List<LandPlot> data) {
        for (LandPlot p : plots) p.clear();
        for (LandPlot d : data) {
            LandPlot p = getPlot(d.getX(), d.getY());
            if (p != null && !d.isEmpty()) p.plant(d.getCrop());
        }
    }
}
