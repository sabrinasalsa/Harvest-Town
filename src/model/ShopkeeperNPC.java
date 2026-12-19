package model;

import controller.QuestManager;

public class ShopkeeperNPC extends NPC {
    private static final int QUEST_ID = 2;
    private final QuestManager questManager;

    public ShopkeeperNPC(String name, String dialogue, int tileX, int tileY, QuestManager qm) {
        super(name, dialogue, tileX, tileY);
        this.questManager = qm;
    }

    @Override
    public boolean isShopkeeper() { return true; }

    @Override
    public String interact(Player p) {
        Quest q = questManager.getQuest(QUEST_ID);
        if (q == null) return name + ": " + dialogue;

        switch (q.getStatus()) {
            case AVAILABLE:
                questManager.acceptQuest(QUEST_ID);
                return name + ": " + dialogue + "\n\nQuest baru: " + q.getTitle() + "\n"
                        + q.getDescription() + "\nHadiah: Rp " + q.getRewardMoney()
                        + " dan jalan ke " + q.getUnlockMap() + ".";
            case ACTIVE:
                int punya = p.getInventory().getQuantity(q.getRequiredItem());
                if (punya >= q.getRequiredAmount() && questManager.finishQuest(QUEST_ID, p)) {
                    return name + ": Terima kasih! Jalan ke " + q.getUnlockMap()
                            + " sudah kubuka.\n(Quest selesai, +Rp " + q.getRewardMoney() + ")";
                }
                return name + ": " + q.getRequiredItem().getName() + "mu baru " + punya + "/"
                        + q.getRequiredAmount() + ". Panen lagi ya!";
            default:
                return name + ": Selamat datang kembali! Mau belanja apa?";
        }
    }
}
