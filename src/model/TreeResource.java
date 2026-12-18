package model;

import java.awt.Color;
import java.util.Random;

public class TreeResource extends Resource {
    private static final Random RANDOM = new Random();

    public TreeResource(int tileX, int tileY) { super(tileX, tileY); }

    @Override public String getItemName() { return "Kayu"; }
    @Override public String getLabel()    { return "Pohon"; }
    @Override public int gather()         { return 2 + RANDOM.nextInt(2); }
    @Override public long getRespawnMillis() { return 30_000; }
    @Override public String getSpriteName()  { return "tree_big"; }
    @Override public String getDepletedSpriteName() { return "res_stump"; }
    @Override public Color getColor()     { return new Color(20, 90, 30); }
}
