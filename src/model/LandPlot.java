package model;

/** Satu petak lahan. Bisa kosong atau berisi satu Tanaman. */
public class LandPlot {
    private final int x, y;
    private Tanaman crop;      // null = kosong

    public LandPlot(int x, int y) { this.x = x; this.y = y; }

    public int getX() { return x; }
    public int getY() { return y; }
    public Tanaman getCrop() { return crop; }
    public boolean isEmpty() { return crop == null; }
    public void plant(Tanaman t) { this.crop = t; }
    public void clear() { this.crop = null; }
}
