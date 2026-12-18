package model;

public class Item implements Sellable {
    public enum Type { SEED, CROP, RESOURCE }

    private final String name;
    private final Type type;
    private final int buyPrice;    // 0 = tidak dijual di toko
    private final int sellPrice;

    public Item(String name, Type type, int buyPrice, int sellPrice) {
        this.name = name;
        this.type = type;
        this.buyPrice = buyPrice;
        this.sellPrice = sellPrice;
    }

    public Item(String name) {
        Item data = ItemCatalog.find(name);
        this.name = name;
        this.type = data != null ? data.type : Type.RESOURCE;
        this.buyPrice = data != null ? data.buyPrice : 0;
        this.sellPrice = data != null ? data.sellPrice : 0;
    }

    @Override public String getName()   { return name; }
    @Override public int getSellPrice() { return sellPrice; }
    public int getBuyPrice() { return buyPrice; }
    public Type getType()    { return type; }

    @Override public boolean equals(Object o) {
        return o instanceof Item && ((Item) o).name.equals(name);
    }
    @Override public String toString() { return name; }
}
