package model;

import java.awt.Color;

/** Padi: cepat matang (2 hari), hasil banyak. Tumbuh hanya jika disiram. */
public class Padi extends Tanaman {
    @Override public String getType()      { return "PADI"; }
    @Override public String getCropName()  { return "Padi"; }
    @Override public String getSeedName()  { return "Benih Padi"; }
    @Override public int getGrowthDays()   { return 2; }
    @Override public Color getColor()      { return new Color(230, 210, 90); }

    @Override
    public void tumbuh() {
        if (ready) return;
        if (watered) daysGrown++;      // hanya tumbuh kalau disiram
        watered = false;               // air habis tiap hari
        cekMatang();
    }

    @Override
    public int panen() { return 3; }
}
