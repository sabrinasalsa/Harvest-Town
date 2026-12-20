package controller;

import dao.LandPlotDAO;
import dao.TransactionDAO;
import model.FarmSave;
import model.GameMapFarm;
import model.GameMapForest;
import model.GameMapVillage;
import model.Item;
import model.LandPlot;
import model.NPC;
import model.Player;
import model.Resource;
import model.Tanaman;
import model.TreeResource;

import java.util.List;

public class GameManager {
    private final Player player;
    private final MapManager mapManager;
    private final FarmingSystem farming;
    private final QuestManager questManager = new QuestManager();
    private final Shop shop = new Shop(new TransactionDAO());
    private volatile String message = "Selamat datang di Harvest Town!";

    private volatile SaveManager saveManager;

    public GameManager(String playerName) {
        this(new Player(playerName), true);
    }

    public GameManager(Player existing, boolean baru) {
        player = existing;
        mapManager = new MapManager(player);

        GameMapFarm farm = new GameMapFarm(questManager);
        mapManager.register(farm, true);
        mapManager.register(new GameMapVillage(questManager), false);  
        mapManager.register(new GameMapForest(questManager), false);   
        questManager.setMapUnlocker(mapManager::unlockMap);          

        farming = new FarmingSystem(farm.getSoilTiles());

        if (baru) {
            player.snapTo(10, 3);
            // benih awal supaya bisa langsung bermain
            for (String jenis : new String[]{"PADI", "JAGUNG", "TOMAT"}) {
                player.getInventory().addItem(new Item(Tanaman.create(jenis, 0).getSeedName()), 5);
            }
        }
    }

    public void selectCrop(String jenis) {
        player.setSelectedCrop(jenis);
        message = "Benih dipilih: " + Tanaman.create(jenis, 0).getSeedName();
    }

    /** Petak tepat di depan pemain. */
    public int frontX() { return player.getTileX() + player.getFacingX(); }
    public int frontY() { return player.getTileY() + player.getFacingY(); }

    public NPC getNpcInFront() {
        return mapManager.getCurrentMap().getNpcAt(frontX(), frontY());
    }

    public String talkTo(NPC npc) {
        SoundManager.playTalk();
        String teks = npc.interact(player);   
        message = "Bicara dengan " + npc.getName();
        return teks;
    }

    public void actOnFrontTile() {
        Resource r = mapManager.getCurrentMap().getResourceAt(frontX(), frontY());
        if (r != null) {
            int jumlah = r.collect(player);       
            if (jumlah > 0) {
                if (r instanceof TreeResource) SoundManager.playChop();
                else SoundManager.playPick();
                questManager.updateProgress(new Item(r.getItemName()), jumlah);
                message = "Mendapat " + jumlah + " " + r.getItemName() + "!";
            } else {
                message = r.getLabel() + " ini belum tumbuh lagi.";
            }
            return;
        }
        if (!(mapManager.getCurrentMap() instanceof GameMapFarm)) { message = "Tidak ada apa-apa di depan."; return; }
        int x = frontX(), y = frontY();
        LandPlot plot = farming.getPlot(x, y);
        if (plot == null) { message = "Tidak ada apa-apa di depan."; return; }

        if (plot.isEmpty()) {
            SoundManager.playPlant();
            message = farming.plantCrop(player, x, y, player.getSelectedCrop());
        } else if (plot.getCrop().siapPanen()) {
            Tanaman t = farming.harvestCrop(x, y);
            if (t != null) {
                SoundManager.playHarvest();
                int jumlah = t.panen();
                Item hasil = new Item(t.getCropName());
                player.getInventory().addItem(hasil, jumlah);
                questManager.updateProgress(hasil, jumlah);
                message = "Panen " + jumlah + " " + t.getCropName() + "!";
            }
        } else {
            SoundManager.playWater();
            message = farming.waterCrop(x, y);
        }
    }

    public synchronized void advanceDay() {
        farming.advanceDay();
        player.setDay(player.getDay() + 1);
        player.setHour(6);
        message = "Hari ke-" + player.getDay() + " dimulai. Tanaman tumbuh.";
    }

    public void saveFarm() {
        if (player.getId() <= 0) { message = "Gagal simpan: pemain belum punya ID (PlayerDAO Anggota 3)."; return; }
        try {
            new LandPlotDAO().save(new FarmSave(player.getId(), farming.snapshot()));
            message = "Lahan tersimpan ke database.";
        } catch (RuntimeException e) {
            message = e.getMessage();
        }
    }

    public void loadFarm() {
        if (player.getId() <= 0) { message = "Gagal muat: pemain belum punya ID (PlayerDAO Anggota 3)."; return; }
        try {
            FarmSave data = new LandPlotDAO().load(player.getId());
            List<LandPlot> plots = data.getPlots();
            farming.loadFrom(plots);
            message = "Lahan dimuat dari database.";
        } catch (RuntimeException e) {
            message = e.getMessage();
        }
    }

    public Player getPlayer() { return player; }
    public MapManager getMapManager() { return mapManager; }
    public FarmingSystem getFarming() { return farming; }
    public QuestManager getQuestManager() { return questManager; }
    public Shop getShop() { return shop; }

    public void setSaveManager(SaveManager sm) { this.saveManager = sm; }
    public SaveManager getSaveManager() { return saveManager; }

    public void saveGame() {
        SaveManager sm = saveManager;
        if (sm == null) { message = "SaveManager belum dipasang."; return; }
        sm.saveAsync(this, pesan -> message = pesan);
    }
    public String getMessage() { return message; }
    public void setMessage(String m) { message = m; }
}
