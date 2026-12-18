package model;

import java.util.ArrayList;
import java.util.List;


public final class ItemCatalog {
    private static final List<Item> ITEMS = new ArrayList<>();

    static {
        add("Benih Padi",   Item.Type.SEED,     10,  5);
        add("Benih Jagung", Item.Type.SEED,     15,  7);
        add("Benih Tomat",  Item.Type.SEED,     20, 10);
        add("Padi",         Item.Type.CROP,      0, 25);
        add("Jagung",       Item.Type.CROP,      0, 35);
        add("Tomat",        Item.Type.CROP,      0, 50);
        add("Kayu",         Item.Type.RESOURCE,  0, 15);
        add("Bunga",        Item.Type.RESOURCE,  0, 20);
    }

    private ItemCatalog() { }

    private static void add(String nama, Item.Type tipe, int beli, int jual) {
        ITEMS.add(new Item(nama, tipe, beli, jual));
    }

    public static Item find(String nama) {
        for (Item i : ITEMS) {
            if (i.getName().equals(nama)) return i;
        }
        return null;
    }

    /** Barang yang dijual toko (harga beli > 0). */
    public static List<Item> buyable() {
        List<Item> hasil = new ArrayList<>();
        for (Item i : ITEMS) if (i.getBuyPrice() > 0) hasil.add(i);
        return hasil;
    }
}
