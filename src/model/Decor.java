package model;

import java.awt.Color;

public class Decor {
    private final String sprite;
    private final int fx, fy, fw, fh;
    private final boolean blocking;

    public Decor(String sprite, int fx, int fy, int fw, int fh, boolean blocking) {
        this.sprite = sprite;
        this.fx = fx; this.fy = fy;
        this.fw = fw; this.fh = fh;
        this.blocking = blocking;
    }

    public boolean blocks(int x, int y) {
        return blocking && x >= fx && x < fx + fw && y >= fy && y < fy + fh;
    }

    public int getSortY() {
        int bawah = (fy + fh) * GameMap.TILE;
        return blocking ? bawah : bawah - 30;
    }

    public String getSprite() { return sprite; }
    public int getFx() { return fx; }
    public int getFy() { return fy; }
    public int getFw() { return fw; }
    public int getFh() { return fh; }
    public boolean isBlocking() { return blocking; }
    public Color getColor() { return new Color(40, 80, 40); }
}
