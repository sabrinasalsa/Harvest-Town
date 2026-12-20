package model;

import java.util.List;

public class InventorySave {
    private final int playerId;
    private final List<InventorySlot> slots;

    public InventorySave(int playerId, List<InventorySlot> slots) {
        this.playerId = playerId;
        this.slots = slots;
    }
    public int getPlayerId() { return playerId; }
    public List<InventorySlot> getSlots() { return slots; }
}
