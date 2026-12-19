package model;

import java.awt.Color;

/** Tomat: 4 hari. Tahan kering: tanpa air tetap tumbuh, tapi hanya tiap 2 hari. */
public class Tomat extends Tanaman {
    private int hariKering = 0;

    @Override public String getType()      { return "TOMAT"; }
    @Override public String getCropName()  { return "Tomat"; }
    @Override public String getSeedName()  { return "Benih Tomat"; }
    @Override public int getGrowthDays()   { return 4; }
    @Override public Color getColor()      { return new Color(220, 50, 50); }

    @Override
    public void tumbuh() {
        if (ready) return;
        if (watered) {
            daysGrown++;
        } else {
            hariKering++;
            if (hariKering % 2 == 0) daysGrown++;
        }
        watered = false;
        cekMatang();
    }

    @Override
    public int panen() { return 2; }
}
