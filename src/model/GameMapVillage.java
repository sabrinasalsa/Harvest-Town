package model;

import controller.QuestManager;

/**
 * Map desa (Village): toko Oliver, rumah bunga, gudang, plaza dengan air mancur.
 * Portal ke Farm (kiri) dan Forest (kanan).
 */
public class GameMapVillage extends GameMap {
    private static final String[] POHON = {"tree_big", "tree_round", "tree_pine"};
    private final QuestManager questManager;

    public GameMapVillage(QuestManager questManager) {
        super("Village", 16, 12);
        this.questManager = questManager;
        buildMap();
    }

    @Override
    protected void buildMap() {
        // jalan utama (mendatar), jalan ke atas-bawah (kolom 8), dan jalan kecil ke pintu toko
        for (int x = 0; x < cols; x++) tiles[6][x] = PATH;
        for (int y = 0; y <= 10; y++) tiles[y][8] = PATH;
        tiles[4][11] = PATH;
        tiles[5][11] = PATH;

        // plaza di kanan bawah
        for (int y = 7; y <= 10; y++) for (int x = 10; x <= 13; x++) tiles[y][x] = PATH;

        // portal: kiri ke Farm, kanan ke Forest (terkunci sampai quest Oliver selesai)
        tiles[6][0] = PORTAL;
        portals.add(new Portal(0, 6, "Farm", cols - 2, 6));
        tiles[6][cols - 1] = PORTAL;
        portals.add(new Portal(cols - 1, 6, "Forest", 1, 6));

        // bangunan
        addBlocking("bld_shop", 10, 2, 3, 2);      // toko Oliver
        addBlocking("bld_cottage", 3, 2, 3, 2);    // rumah bunga
        addBlocking("bld_shed", 2, 8, 3, 2);       // gudang
        addBlocking("fountain", 11, 8, 2, 2);      // air mancur di plaza

        // pohon di tepi peta
        int[][] tepi = {
            {1, 1}, {7, 1}, {9, 1}, {14, 1},
            {0, 2}, {0, 4}, {0, 8}, {0, 10},
            {15, 2}, {15, 4}, {15, 8}, {15, 10},
            {0, 11}, {1, 11}, {3, 11}, {5, 11}, {7, 11}, {9, 11}, {11, 11}, {13, 11}, {15, 11}
        };
        for (int i = 0; i < tepi.length; i++) addBlocking(POHON[i % POHON.length], tepi[i][0], tepi[i][1]);

        // semak dan batu
        addBlocking("bush", 2, 4);
        addBlocking("bush", 6, 4);
        addBlocking("rock_b", 6, 9);
        addBlocking("log_c", 5, 10);
        addBlocking("woodpile", 14, 4);

        // bunga (bisa diinjak)
        addFlat("flower_red", 3, 4);     addFlat("flower_yellow", 4, 4);  addFlat("flower_red", 5, 4);
        addFlat("tulip_red", 2, 5);      addFlat("flower_blue", 6, 5);    addFlat("flower_blue", 9, 8);
        addFlat("flower_yellow", 7, 8);  addFlat("flower_mix", 9, 10);    addFlat("flower_red", 14, 3);

        // NPC Oliver berdiri di dekat teras toko
        npcs.add(new ShopkeeperNPC("Oliver", "Selamat datang di toko desa!", 9, 4, questManager));
    }
}
