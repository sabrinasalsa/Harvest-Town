package view;

import controller.GameManager;
import model.Quest;
import model.QuestStatus;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class QuestPanel extends JPanel {
    private final GameManager gm;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Quest", "NPC", "Syarat", "Progres", "Hadiah", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public QuestPanel(GameManager gm) {
        this.gm = gm;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setPreferredSize(new Dimension(700, 260));

        JTable tabel = new JTable(model);
        tabel.setRowHeight(26);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(120);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(60);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(90);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(60);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(150);
        tabel.getColumnModel().getColumn(5).setPreferredWidth(110);
        add(new JLabel("Daftar Quest"), BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        refresh();
    }

    public void refresh() {
        model.setRowCount(0);
        for (Quest q : gm.getQuestManager().getAllQuests()) {
            int butuh = q.getRequiredAmount();
            String progres;
            if (q.getStatus() == QuestStatus.COMPLETED) {
                progres = butuh + "/" + butuh;
            } else if (q.getStatus() == QuestStatus.ACTIVE) {
                int punya = gm.getPlayer().getInventory().getQuantity(q.getRequiredItem());
                progres = Math.min(punya, butuh) + "/" + butuh;
            } else {
                progres = "-";
            }
            String hadiah = "Rp " + q.getRewardMoney()
                    + (q.getUnlockMap() != null ? " + buka " + q.getUnlockMap() : "");
            model.addRow(new Object[]{q.getTitle(), q.getNpcName(),
                    butuh + " " + q.getRequiredItem().getName(), progres, hadiah, teks(q.getStatus())});
        }
    }

    private String teks(QuestStatus s) {
        switch (s) {
            case ACTIVE:    return "Berjalan";
            case COMPLETED: return "Selesai";
            default:        return "Belum diambil";
        }
    }

    public static void showDialog(Component parent, GameManager gm) {
        Window w = SwingUtilities.getWindowAncestor(parent);
        JDialog d = new JDialog(w, "Quest", Dialog.ModalityType.APPLICATION_MODAL);
        QuestPanel panel = new QuestPanel(gm);
        Timer timer = new Timer(500, e -> panel.refresh());
        d.setContentPane(panel);
        d.pack();
        d.setLocationRelativeTo(w);
        timer.start();
        d.setVisible(true);
        timer.stop();
    }
}
