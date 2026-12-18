package model;

import java.awt.Color;
public abstract class Resource {
    protected final int tileX, tileY;
    private volatile long respawnAt = 0;

    protected Resource(int tileX, int tileY) {
        this.tileX = tileX;
        this.tileY = tileY;
    }

    public abstract String getItemName();       
    public abstract String getLabel();          
    public abstract int gather();               
    public abstract long getRespawnMillis();    
    public abstract String getSpriteName();     
    public abstract Color getColor();           
    
    public String getDepletedSpriteName() { return null; }

    public boolean isAvailable() { return System.currentTimeMillis() >= respawnAt; }

    public synchronized int collect(Player p) {
        if (!isAvailable()) return 0;
        int jumlah = gather();                         
        p.getInventory().addItem(new Item(getItemName()), jumlah);
        respawnAt = System.currentTimeMillis() + getRespawnMillis();
        return jumlah;
    }

    public int getTileX() { return tileX; }
    public int getTileY() { return tileY; }
}
