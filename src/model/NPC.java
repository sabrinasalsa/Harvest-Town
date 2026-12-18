package model;

/** Kelas ABSTRACT semua NPC. Subclass wajib mengisi interact() (POLIMORFISME). */
public abstract class NPC implements Interactable {
    protected String name;
    protected String dialogue;
    protected int tileX, tileY;

    public NPC(String name, String dialogue, int tileX, int tileY) {
        this.name = name;
        this.dialogue = dialogue;
        this.tileX = tileX;
        this.tileY = tileY;
    }

    public String getName()     { return name; }
    public String getDialogue() { return dialogue; }
    public int getTileX()       { return tileX; }
    public int getTileY()       { return tileY; }

    /** NPC yang membuka toko setelah dialog meng-override ini. */
    public boolean isShopkeeper() { return false; }

    @Override
    public abstract String interact(Player p);
}
