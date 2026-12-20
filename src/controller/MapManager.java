package controller;

import model.GameMap;
import model.Player;

import java.util.ArrayList;
import java.util.List;

public class MapManager {
    private final List<GameMap> maps = new ArrayList<>();
    private final List<String> unlocked = new ArrayList<>();  
    private final Player player;
    private GameMap current;
    private String lastMessage = "";

    public MapManager(Player player) { this.player = player; }

    public void register(GameMap map, boolean unlockedByDefault) {
        maps.add(map);
        if (unlockedByDefault) unlockMap(map.getName());
        if (current == null) current = map;
    }

    public boolean changeMap(String namaMap, int x, int y) {
        GameMap target = getMap(namaMap);
        if (target == null) {
            lastMessage = "Map " + namaMap + " belum tersedia.";
            return false;
        }
        if (!isUnlocked(namaMap)) {
            lastMessage = "Map " + namaMap + " masih terkunci. Selesaikan quest dulu.";
            return false;
        }
        current = target;
        player.setCurrentMap(namaMap);
        player.snapTo(x, y);
        lastMessage = "Pindah ke " + namaMap;
        return true;
    }

    public void unlockMap(String namaMap) {
        if (!unlocked.contains(namaMap)) unlocked.add(namaMap);
    }

    public boolean isUnlocked(String namaMap) { return unlocked.contains(namaMap); }

    public List<String> getUnlockedMaps() { return new ArrayList<>(unlocked); }

    public GameMap getMap(String nama) {
        for (GameMap m : maps) {
            if (m.getName().equals(nama)) return m;
        }
        return null;
    }

    public GameMap getCurrentMap() { return current; }
    public String getLastMessage() { return lastMessage; }
}
