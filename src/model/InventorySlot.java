package model;

public class InventorySlot {
    private final Item item;
    private int quantity;

    public InventorySlot(Item item, int quantity) {
        this.item = item;
        this.quantity = quantity;
    }

    public Item getItem()     { return item; }
    public int getQuantity()  { return quantity; }
    public void tambah(int n) { quantity += n; }
    public void kurangi(int n) { quantity -= n; }
}
