package view;

import controller.GameManager;
import model.GameMap;
import model.GameMapForest;
import model.Item;
import model.Quest;
import model.QuestStatus;
import model.Resource;
import model.TreeResource;

import javax.swing.*;
import java.awt.*;

/** Strip info hutan: jumlah pohon/bunga siap, kayu di tas, progres quest Rowan. */
public class ForestPanel extends JPanel {
    private static final int QUEST_ROWAN = 3;

    private final GameManager gm;
    private final JLabel label = new JLabel(" ");

    public ForestPanel(GameManager gm) {
        this.gm = gm;
        setLayout(new FlowLayout(FlowLayout.LEFT, 12, 3));
        setBackground(new Color(35, 80, 45));
        label.setForeground(new Color(225, 245, 225));
        label.setFont(new Font("SansSerif", Font.PLAIN, 12));
        add(label);
        refresh();
    }

    public void refresh() {
        String teks;
        GameMap map = gm.getMapManager().getCurrentMap();

        if (map instanceof GameMapForest) {
            int pohonSiap = 0, pohon = 0, bungaSiap = 0, bunga = 0;
            for (Resource r : map.getResources()) {
                if (r instanceof TreeResource) { pohon++; if (r.isAvailable()) pohonSiap++; }
                else { bunga++; if (r.isAvailable()) bungaSiap++; }
            }
            Quest q = gm.getQuestManager().getQuest(QUEST_ROWAN);
            int kayu = gm.getPlayer().getInventory().getQuantity(new Item("Kayu"));
            String quest = q.getStatus() == QuestStatus.COMPLETED ? "selesai"
                    : q.getStatus() == QuestStatus.ACTIVE ? "Kayu " + Math.min(kayu, q.getRequiredAmount()) + "/" + q.getRequiredAmount()
                    : "bicara dengan Rowan";
            teks = "Whispering Forest   |   Pohon siap: " + pohonSiap + "/" + pohon
                 + "   |   Bunga siap: " + bungaSiap + "/" + bunga
                 + "   |   Quest Rowan: " + quest + "   |   E: kumpulkan";
        } else if (!gm.getMapManager().isUnlocked("Village")) {
            teks = "Village masih terkunci: selesaikan quest Clara di Farm.";
        } else if (gm.getMapManager().isUnlocked("Forest")) {
            teks = "Whispering Forest terbuka: lewat portal di ujung kanan Village.";
        } else {
            teks = "Whispering Forest masih terkunci: selesaikan quest Oliver di Village.";
        }
        if (!teks.equals(label.getText())) label.setText(teks);
    }
}
