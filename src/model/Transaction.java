package model;

public class Transaction {
    public enum Type { BUY, SELL }

    private int id;
    private final int playerId;
    private final String itemName;
    private final Type type;
    private final int quantity;
    private final int totalPrice;
    private final int gameDay;

    public Transaction(int playerId, String itemName, Type type, int quantity, int totalPrice, int gameDay) {
        this.playerId = playerId;
        this.itemName = itemName;
        this.type = type;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.gameDay = gameDay;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getPlayerId() { return playerId; }
    public String getItemName() { return itemName; }
    public Type getType() { return type; }
    public int getQuantity() { return quantity; }
    public int getTotalPrice() { return totalPrice; }
    public int getGameDay() { return gameDay; }

    @Override public String toString() {
        return "Hari " + gameDay + ": " + type + " " + quantity + " " + itemName + " = Rp " + totalPrice;
    }
}
