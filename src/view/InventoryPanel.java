package view;

import controller.GameManager;
import model.InventorySlot;
import model.Item;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class InventoryPanel extends JPanel {
    private final GameManager gm;
    private final JLabel uang = new JLabel();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Barang", "Jenis", "Jumlah", "Harga Jual"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public InventoryPanel(GameManager gm) {
        this.gm = gm;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setPreferredSize(new Dimension(460, 340));

        uang.setFont(new Font("SansSerif", Font.BOLD, 15));
        JTable tabel = new JTable(model);
        tabel.setRowHeight(24);
        add(uang, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        refresh();
    }

    public void refresh() {
        uang.setText("Uang: Rp " + gm.getPlayer().getMoney());
        model.setRowCount(0);
        for (InventorySlot e : gm.getPlayer().getInventory().getAll()) {
            Item i = e.getItem();
            model.addRow(new Object[]{i.getName(), jenis(i.getType()), e.getQuantity(),
                    i.getSellPrice() > 0 ? "Rp " + i.getSellPrice() : "-"});
        }
    }

    private String jenis(Item.Type t) {
        switch (t) {
            case SEED: return "Benih";
            case CROP: return "Hasil panen";
            default:   return "Resource";
        }
    }

    public static void showDialog(Component parent, GameManager gm) {
        Window w = SwingUtilities.getWindowAncestor(parent);
        JDialog d = new JDialog(w, "Inventori", Dialog.ModalityType.APPLICATION_MODAL);
        InventoryPanel panel = new InventoryPanel(gm);
        Timer timer = new Timer(500, e -> panel.refresh());
        d.setContentPane(panel);
        d.pack();
        d.setLocationRelativeTo(w);
        timer.start();
        d.setVisible(true);
        timer.stop();
    }
}
