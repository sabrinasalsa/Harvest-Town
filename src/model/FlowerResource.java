package model;

import java.awt.Color;
import java.util.Random;

public class FlowerResource extends Resource {
    private static final Random RANDOM = new Random();

    private static final String[] GAMBAR = { "flower_red", "flower_yellow", "flower_blue", "flower_mix" };

    public FlowerResource(int tileX, int tileY) {
        super(tileX, tileY);
    }

    @Override
    public String getItemName() {
        return "Bunga";
    }

    @Override
    public String getLabel() {
        return "Bunga";
    }

    @Override
    public int gather() {
        return 1 + RANDOM.nextInt(2);
    }

    @Override
    public long getRespawnMillis() {
        return 20_000;
    }

    @Override
    public String getSpriteName() {
        return GAMBAR[(tileX * 3 + tileY) % GAMBAR.length];
    }

    @Override
    public Color getColor() {
        return new Color(230, 80, 160);
    }
}
