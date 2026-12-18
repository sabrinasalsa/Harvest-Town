package model;

public class Quest {
    private final int id;
    private final String npcName;
    private final String title;
    private final String description;
    private final Item requiredItem;
    private final int requiredAmount;
    private final int rewardMoney;
    private final String unlockMap;     // null jika tidak membuka map
    private QuestStatus status = QuestStatus.AVAILABLE;
    private int progress = 0;

    public Quest(int id, String npcName, String title, String description,
                Item requiredItem, int requiredAmount, int rewardMoney, String unlockMap) {
        this.id = id;
        this.npcName = npcName;
        this.title = title;
        this.description = description;
        this.requiredItem = requiredItem;
        this.requiredAmount = requiredAmount;
        this.rewardMoney = rewardMoney;
        this.unlockMap = unlockMap;
    }

    public int getId() { return id; }
    public String getNpcName() { return npcName; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Item getRequiredItem() { return requiredItem; }
    public int getRequiredAmount() { return requiredAmount; }
    public int getRewardMoney() { return rewardMoney; }
    public String getUnlockMap() { return unlockMap; }
    public QuestStatus getStatus() { return status; }
    public void setStatus(QuestStatus s) { status = s; }
    public int getProgress() { return progress; }
    public void setProgress(int p) { progress = Math.max(0, Math.min(p, requiredAmount)); }
}
