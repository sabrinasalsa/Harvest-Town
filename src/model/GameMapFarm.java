package model;

import controller.QuestManager;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public class GameMapFarm extends GameMap {
    private static final String[] POHON = {"tree_big", "tree_round", "tree_pine"};

    private final List<int[]> soilTiles = new ArrayList<>();
    private final QuestManager questManager;

    public GameMapFarm(QuestManager questManager) {
        super("Farm", 16, 12);
        this.questManager = questManager;
        buildMap();
    }

    @Override
    protected void buildMap() {

        for (int y = 0; y <= 10; y++) tiles[y][10] = PATH;
        for (int x = 10; x < cols - 1; x++) tiles[6][x] = PATH;
        
        for (int y = 9; y <= 10; y++) for (int x = 12; x <= 14; x++) tiles[y][x] = WATER;

        for (int y = 4; y <= 8; y += 2) {
            for (int x = 3; x <= 8; x++) {
                tiles[y][x] = SOIL;
                soilTiles.add(new int[]{x, y});
            }
        }

        tiles[6][cols - 1] = PORTAL;
        portals.add(new Portal(cols - 1, 6, "Village", 1, 6));

        addBlocking("bld_barn", 1, 1, 3, 2);     
        addBlocking("bld_shed", 12, 1, 3, 2);    

        int[][] tepi = {
            {0, 1}, {5, 1}, {7, 1}, {9, 1},
            {0, 3}, {0, 5}, {0, 7}, {0, 9},
            {15, 2}, {15, 4}, {15, 8}, {15, 10},
            {0, 11}, {1, 11}, {3, 11}, {5, 11}, {7, 11}, {9, 11}, {11, 11}, {13, 11}, {15, 11}
        };
        for (int i = 0; i < tepi.length; i++) addBlocking(POHON[i % POHON.length], tepi[i][0], tepi[i][1]);

        addBlocking("bush", 11, 3);
        addBlocking("bush", 2, 10);
        addBlocking("rock_a", 13, 7);
        addBlocking("rock_c", 9, 10);
        addBlocking("logstack", 14, 3);

        addFlat("flower_red", 1, 4);     addFlat("flower_red", 1, 8);     addFlat("flower_red", 11, 2);
        addFlat("flower_yellow", 12, 7); addFlat("flower_yellow", 9, 9);  addFlat("flower_yellow", 14, 5);
        addFlat("flower_blue", 2, 9);    addFlat("flower_blue", 13, 4);   addFlat("tulip_red", 11, 8);
        addFlat("mushroom_a", 11, 10);   addFlat("mushroom_a", 1, 6);     addFlat("fern_a", 1, 5);

        npcs.add(new FarmerNPC("Clara", "Halo! Tanamanku butuh bantuan.", 12, 5, questManager));
    }

    public List<int[]> getSoilTiles() { return soilTiles; }

    @Override
    public Color getAmbientColor() { return null; }
}
