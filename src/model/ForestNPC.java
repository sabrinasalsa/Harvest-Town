package model;

import controller.QuestManager;

public class ForestNPC extends NPC {
    private static final int QUEST_ID = 3;
    private final QuestManager questManager;

    public ForestNPC(String name, String dialogue, int tileX, int tileY, QuestManager qm) {
        super(name, dialogue, tileX, tileY);
        this.questManager = qm;
    }

    @Override
    public String interact(Player p) {
        Quest q = questManager.getQuest(QUEST_ID);
        if (q == null) return name + ": " + dialogue;

        switch (q.getStatus()) {
            case AVAILABLE:
                questManager.acceptQuest(QUEST_ID);
                return name + ": " + dialogue + "\n\nQuest baru: " + q.getTitle() + "\n"
                        + q.getDescription() + "\nTekan E di depan pohon untuk mengumpulkan kayu."
                        + "\nHadiah: Rp " + q.getRewardMoney() + ".";
            case ACTIVE:
                int punya = p.getInventory().getQuantity(q.getRequiredItem());
                if (punya >= q.getRequiredAmount() && questManager.finishQuest(QUEST_ID, p)) {
                    return name + ": Kayu yang bagus. Hutan berterima kasih padamu!\n(Quest selesai, +Rp "
                            + q.getRewardMoney() + ")";
                }
                return name + ": Kayumu baru " + punya + "/" + q.getRequiredAmount()
                        + ". Pohon akan tumbuh lagi kalau kehabisan.";
            default:
                return name + ": Hutan ini selalu terbuka untukmu.";
        }
    }
}
