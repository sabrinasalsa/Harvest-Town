package model;

import controller.QuestManager;

/** Clara, petani di Farm. Memberi quest tomat (quest id 1). */
public class FarmerNPC extends NPC {
    private static final int QUEST_ID = 1;
    private static final int JUMLAH = 3;
    private static final int HADIAH = 60;

    private final QuestManager questManager;

    public FarmerNPC(String name, String dialogue, int tileX, int tileY, QuestManager qm) {
        super(name, dialogue, tileX, tileY);
        this.questManager = qm;
    }

    /** POLIMORFISME: tiap NPC punya interact() sendiri. */
    @Override
    public String interact(Player p) {
        QuestStatus st = questManager.getStatus(QUEST_ID);
        Item tomat = new Item("Tomat");

        if (st == QuestStatus.AVAILABLE) {
            questManager.acceptQuest(QUEST_ID);
            return name + ": " + dialogue + "\nBisa panenkan " + JUMLAH
                    + " Tomat untukku? Hadiahnya Rp " + HADIAH + ".\n(Quest diterima)";
        }
        if (st == QuestStatus.ACTIVE) {
            int punya = p.getInventory().getQuantity(tomat);
            if (punya >= JUMLAH) {
                p.getInventory().removeItem(tomat, JUMLAH);
                p.addMoney(HADIAH);   // catatan: pindahkan ke QuestManager Anggota 2 bila sudah ada
                questManager.completeQuest(QUEST_ID);
                return name + ": Terima kasih banyak!\n(Quest selesai, +Rp " + HADIAH + ")";
            }
            return name + ": Tomatmu baru " + punya + "/" + JUMLAH + ". Semangat!";
        }
        return name + ": Tanamanmu hebat, terima kasih sudah membantu!";
    }
}
