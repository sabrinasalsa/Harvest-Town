package model;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public abstract class GameMap {
    public static final int TILE = 48;
    public static final int GRASS = 0, SOIL = 1, PATH = 2, TREE = 3, PORTAL = 4, WATER = 5;

    protected final String name;
    protected final int cols, rows;
    protected final int[][] tiles;
    protected final List<Portal> portals = new ArrayList<>();
    protected final List<NPC> npcs = new ArrayList<>();
    protected final List<Resource> resources = new ArrayList<>();
    protected final List<Decor> decors = new ArrayList<>();
    private final int[][] variants;

    protected GameMap(String name, int cols, int rows) {
        this.name = name;
        this.cols = cols;
        this.rows = rows;
        this.tiles = new int[rows][cols];

        this.variants = new int[rows][cols];
        Random acak = new Random(name.charAt(0) * 1000L + 7);
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                double r = acak.nextDouble();
                variants[y][x] = r < 0.50 ? 0 : r < 0.72 ? 1 : r < 0.88 ? 2 : r < 0.95 ? 3 : 4 + acak.nextInt(2);
            }
        }
    }

    protected abstract void buildMap();

    public boolean isWalkable(int x, int y) {
        if (x < 0 || y < 0 || x >= cols || y >= rows)
            return false;
        int t = tiles[y][x];
        if (t == TREE || t == WATER || t == SOIL)
            return false;
        for (Decor d : decors)
            if (d.blocks(x, y))
                return false;
        return getNpcAt(x, y) == null;
    }

    public NPC getNpcAt(int x, int y) {
        for (NPC n : npcs)
            if (n.getTileX() == x && n.getTileY() == y)
                return n;
        return null;
    }

    protected void addBlocking(String sprite, int x, int y) {
        decors.add(new Decor(sprite, x, y, 1, 1, true));
    }

    protected void addBlocking(String sprite, int x, int y, int w, int h) {
        decors.add(new Decor(sprite, x, y, w, h, true));
    }

    protected void addFlat(String sprite, int x, int y) {
        decors.add(new Decor(sprite, x, y, 1, 1, false));
    }

    protected void addFlat(String sprite, int x, int y, int w) {
        decors.add(new Decor(sprite, x, y, w, 1, false));
    }

    public List<Decor> getDecors() {
        return decors;
    }

    public int getVariant(int x, int y) {
        return variants[y][x];
    }

    public java.awt.Color getAmbientColor() {
        return null;
    }

    public int edgeMask(int x, int y, int sama1, int sama2) {
        int[] dx = { 0, 1, 0, -1 };
        int[] dy = { -1, 0, 1, 0 };
        int mask = 0;
        for (int i = 0; i < 4; i++) {
            int nx = x + dx[i], ny = y + dy[i];
            if (nx < 0 || ny < 0 || nx >= cols || ny >= rows)
                continue;
            int t = tiles[ny][nx];
            if (t != sama1 && t != sama2)
                mask |= (1 << i);
        }
        return mask;
    }

    public Resource getResourceAt(int x, int y) {
        for (Resource r : resources)
            if (r.getTileX() == x && r.getTileY() == y)
                return r;
        return null;
    }

    public List<Resource> getResources() {
        return resources;
    }

    public List<Portal> getPortals() {
        return portals;
    }

    public Portal getPortalAt(int x, int y) {
        for (Portal p : portals)
            if (p.getTileX() == x && p.getTileY() == y)
                return p;
        return null;
    }

    public Color getTileColor(int type) {
        switch (type) {
            case SOIL:
                return new Color(120, 85, 55);
            case PATH:
                return new Color(205, 185, 140);
            case TREE:
                return new Color(30, 100, 40);
            case PORTAL:
                return new Color(240, 230, 120);
            case WATER:
                return new Color(70, 130, 210);
            default:
                return new Color(110, 180, 70);
        }
    }

    public String getName() {
        return name;
    }

    public int getCols() {
        return cols;
    }

    public int getRows() {
        return rows;
    }

    public int getTile(int x, int y) {
        return tiles[y][x];
    }

    public List<NPC> getNpcs() {
        return npcs;
    }
}
