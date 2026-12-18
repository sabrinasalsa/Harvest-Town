package controller;

import model.Item;
import model.Player;
import model.Quest;
import model.QuestStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;


public class QuestManager {
    private final List<Quest> quests = new ArrayList<>();
    private Consumer<String> mapUnlocker;   // diisi GameManager: nama map -> unlockMap

    public QuestManager() {
        quests.add(new Quest(1, "Clara", "Panen Tomat",
                "Kumpulkan 3 Tomat untuk Clara.", new Item("Tomat"), 3, 60, "Village"));
        quests.add(new Quest(2, "Oliver", "Kunci Hutan",
                "Bawakan 5 Padi untuk membuka jalan ke Whispering Forest.", new Item("Padi"), 5, 50, "Forest"));
        quests.add(new Quest(3, "Rowan", "Kayu untuk Rowan",
                "Kumpulkan 5 Kayu di hutan.", new Item("Kayu"), 5, 80, null));
    }

    public void setMapUnlocker(Consumer<String> unlocker) { this.mapUnlocker = unlocker; }


    public synchronized void acceptQuest(int id) {
        Quest q = getQuest(id);
        if (q != null && q.getStatus() == QuestStatus.AVAILABLE) q.setStatus(QuestStatus.ACTIVE);
    }

    public synchronized void updateProgress(Item item, int jumlah) {
        for (Quest q : quests) {
            if (q.getStatus() == QuestStatus.ACTIVE && q.getRequiredItem().equals(item)) {
                q.setProgress(q.getProgress() + jumlah);
            }
        }
    }

    public synchronized void completeQuest(int id) {
        Quest q = getQuest(id);
        if (q != null) {
            q.setStatus(QuestStatus.COMPLETED);
            q.setProgress(q.getRequiredAmount());
            if (q.getUnlockMap() != null && mapUnlocker != null) mapUnlocker.accept(q.getUnlockMap());
        }
    }

    public synchronized boolean finishQuest(int id, Player p) {
        Quest q = getQuest(id);
        if (q == null || q.getStatus() != QuestStatus.ACTIVE) return false;
        if (!p.getInventory().removeItem(q.getRequiredItem(), q.getRequiredAmount())) return false;

        p.addMoney(q.getRewardMoney());
        if (q.getUnlockMap() != null && mapUnlocker != null) mapUnlocker.accept(q.getUnlockMap());
        completeQuest(id);
        return true;
    }

    public synchronized QuestStatus getStatus(int id) {
        Quest q = getQuest(id);
        return q == null ? QuestStatus.AVAILABLE : q.getStatus();
    }

    public synchronized Quest getQuest(int id) {
        for (Quest q : quests) if (q.getId() == id) return q;
        return null;
    }

    public synchronized List<Quest> getAllQuests() { return new ArrayList<>(quests); }

    public synchronized void restore(int id, QuestStatus status, int progress) {
        Quest q = getQuest(id);
        if (q != null) { q.setStatus(status); q.setProgress(progress); }
    }
}
