package model;

import controller.QuestManager;

import java.awt.Color;


public class GameMapForest extends GameMap {
    private final QuestManager questManager;

    public GameMapForest(QuestManager questManager) {
        super("Forest", 16, 12);
        this.questManager = questManager;
        buildMap();
    }

    @Override
    protected void buildMap() {
        for (int y = 0; y < rows; y++) { tiles[y][6] = WATER; tiles[y][7] = WATER; }

        for (int x = 1; x <= 12; x++) tiles[6][x] = PATH;
        addFlat("bridge", 6, 6, 2);

        tiles[6][0] = PORTAL;
        portals.add(new Portal(0, 6, "Village", cols - 2, 6));

        int[][] pohon = {
            {0, 1}, {1, 1}, {3, 1}, {5, 1}, {9, 1}, {11, 1}, {13, 1}, {14, 1},
            {0, 2}, {0, 4}, {0, 8}, {0, 10}, {0, 11},
            {1, 11}, {2, 11}, {4, 11}, {5, 11}, {8, 11}, {10, 11}, {12, 11}, {13, 11}, {15, 11},
            {15, 2}, {15, 3}, {15, 5}, {15, 7}, {15, 9}, {15, 10},
            {2, 2}, {1, 4}, {1, 9}, {3, 10}, {5, 9}, {5, 2},
            {14, 3}, {14, 8}, {13, 9}, {11, 2}, {10, 10},
            {4, 3}, {9, 2}, {2, 9}, {4, 9}, {10, 9}, {13, 7}
        };
        for (int[] t : pohon) resources.add(new TreeResource(t[0], t[1]));

        addBlocking("rock_a", 1, 8);
        addBlocking("rock_d", 13, 3);
        addBlocking("rock_e", 4, 7);
        addBlocking("log_a", 8, 9);
        addBlocking("log_c", 9, 7);
        addBlocking("stump", 3, 7);
        addBlocking("stump2", 10, 4);
        addBlocking("logstack", 14, 6);
        addBlocking("bush", 5, 4);
        addBlocking("bush", 8, 2);

        addBlocking("campfire", 11, 5);

        addFlat("mushroom_a", 3, 4);   addFlat("mushroom_b", 5, 7);   addFlat("mushroom_c", 9, 5);
        addFlat("mushroom_b", 12, 8);
        addFlat("fern_a", 1, 7);       addFlat("fern_b", 5, 5);       addFlat("fern_c", 8, 8);
        addFlat("fern_d", 9, 3);       addFlat("fern_e", 14, 5);      addFlat("fern_a", 11, 9);
        addFlat("flower_yellow", 4, 5); addFlat("flower_blue2", 10, 8); addFlat("tulip_red", 12, 7);

        int[][] bunga = {{3, 5}, {2, 8}, {9, 8}, {11, 8}, {8, 4}};
        for (int[] t : bunga) resources.add(new FlowerResource(t[0], t[1]));

        // NPC Rowan
        npcs.add(new ForestNPC("Rowan", "Hutan ini berbisik... bantu aku mengumpulkan kayu.", 12, 4, questManager));
    }

    @Override
    public boolean isWalkable(int x, int y) {
        return super.isWalkable(x, y) && getResourceAt(x, y) == null;
    }

    @Override
    public Color getAmbientColor() { return new Color(10, 50, 25, 42); }
}
