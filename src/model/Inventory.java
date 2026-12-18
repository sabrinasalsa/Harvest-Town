package model;

import java.util.ArrayList;
import java.util.List;

public class Inventory {
    private final List<InventorySlot> slots = new ArrayList<>();

    private InventorySlot cari(Item item) {
        for (InventorySlot s : slots) {
            if (s.getItem().equals(item)) return s;
        }
        return null;
    }

    public synchronized void addItem(Item item, int jumlah) {
        if (jumlah <= 0) return;
        InventorySlot s = cari(item);
        if (s == null) slots.add(new InventorySlot(item, jumlah));
        else s.tambah(jumlah);
    }

    public synchronized boolean removeItem(Item item, int jumlah) {
        if (jumlah <= 0) return false;
        InventorySlot s = cari(item);
        if (s == null || s.getQuantity() < jumlah) return false;
        if (s.getQuantity() == jumlah) slots.remove(s);
        else s.kurangi(jumlah);
        return true;
    }

    public synchronized int getQuantity(Item item) {
        InventorySlot s = cari(item);
        return s == null ? 0 : s.getQuantity();
    }

    public synchronized List<InventorySlot> getAll() {
        List<InventorySlot> salinan = new ArrayList<>();
        for (InventorySlot s : slots) salinan.add(new InventorySlot(s.getItem(), s.getQuantity()));
        return salinan;
    }

    public synchronized boolean isEmpty() { return slots.isEmpty(); }
}
