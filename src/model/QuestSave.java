package model;

import java.util.List;

public class QuestSave {
    public static class Entry {
        public final int questId;
        public final QuestStatus status;
        public final int progress;
        public Entry(int questId, QuestStatus status, int progress) {
            this.questId = questId;
            this.status = status;
            this.progress = progress;
        }
    }

    private final int playerId;
    private final List<Entry> entries;

    public QuestSave(int playerId, List<Entry> entries) {
        this.playerId = playerId;
        this.entries = entries;
    }
    public int getPlayerId() { return playerId; }
    public List<Entry> getEntries() { return entries; }
}
