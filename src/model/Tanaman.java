package model;

import java.awt.Color;

public abstract class Tanaman implements Growable {
    protected int daysGrown;
    protected boolean watered;
    protected boolean ready;
    protected int plantedDay;

    public abstract String getType();     
    public abstract String getCropName();  
    public abstract String getSeedName(); 
    public abstract int getGrowthDays(); 
    public abstract Color getColor();      
    @Override public abstract void tumbuh(); 
    @Override public abstract int panen();  

    // ---- method umum ----
    public void siram() { watered = true; }
    public boolean isWatered() { return watered; }
    @Override public boolean siapPanen() { return ready; }
    public int getDaysGrown() { return daysGrown; }
    public boolean isReady() { return ready; }
    public int getPlantedDay() { return plantedDay; }

    /** 0 = baru ditanam, 1 = tumbuh, 2 = siap panen. */
    public int getStage() {
        if (ready) return 2;
        return daysGrown > 0 ? 1 : 0;
    }

    protected void cekMatang() {
        if (daysGrown >= getGrowthDays()) ready = true;
    }

    /** Dipakai saat memuat dari database. */
    public void restore(int daysGrown, boolean watered, boolean ready) {
        this.daysGrown = daysGrown;
        this.watered = watered;
        this.ready = ready;
    }

    /** Pabrik objek berdasarkan jenis (dipakai DAO dan FarmingSystem). */
    public static Tanaman create(String type, int plantedDay) {
        Tanaman t;
        switch (type.toUpperCase()) {
            case "PADI":   t = new Padi();   break;
            case "JAGUNG": t = new Jagung(); break;
            case "TOMAT":  t = new Tomat();  break;
            default: throw new IllegalArgumentException("Jenis tanaman tidak dikenal: " + type);
        }
        t.plantedDay = plantedDay;
        return t;
    }

    public Tanaman copy() {
        Tanaman t = create(getType(), plantedDay);
        t.restore(daysGrown, watered, ready);
        return t;
    }
}
