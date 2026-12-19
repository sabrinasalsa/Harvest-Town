package model;

import java.awt.Color;

/** Jagung: 3 hari, hasil sedang. Tumbuh hanya jika disiram. */
public class Jagung extends Tanaman {
    @Override public String getType()      { return "JAGUNG"; }
    @Override public String getCropName()  { return "Jagung"; }
    @Override public String getSeedName()  { return "Benih Jagung"; }
    @Override public int getGrowthDays()   { return 3; }
    @Override public Color getColor()      { return new Color(250, 190, 40); }

    @Override
    public void tumbuh() {
        if (ready) return;
        if (watered) daysGrown++;
        watered = false;
        cekMatang();
    }

    @Override
    public int panen() { return 2; }
}
