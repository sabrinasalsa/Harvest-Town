package view;

import controller.GameManager;
import controller.Shop;
import model.InventorySlot;
import model.Item;
import model.Player;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ShopPanel extends JPanel {
    private final GameManager gm;
    private final Shop shop;

    private final JLabel uang = new JLabel();
    private final JLabel pesan = new JLabel(" ");
    private final DefaultTableModel beliModel = tabelModel("Barang", "Harga Beli", "Dimiliki");
    private final DefaultTableModel jualModel = tabelModel("Barang", "Harga Jual", "Jumlah");
    private final JTable beliTabel = new JTable(beliModel);
    private final JTable jualTabel = new JTable(jualModel);
    private final JSpinner beliJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
    private final JSpinner jualJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
    private final List<Item> daftarBeli = new ArrayList<>();
    private final List<Item> daftarJual = new ArrayList<>();

    public ShopPanel(GameManager gm) {
        this.gm = gm;
        this.shop = gm.getShop();
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setPreferredSize(new Dimension(520, 380));

        uang.setFont(new Font("SansSerif", Font.BOLD, 15));
        add(uang, BorderLayout.NORTH);

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Beli", halaman(beliTabel, beliJumlah, "Beli", e -> beli()));
        tab.addTab("Jual", halaman(jualTabel, jualJumlah, "Jual", e -> jual()));
        add(tab, BorderLayout.CENTER);
        add(pesan, BorderLayout.SOUTH);
        refresh();
    }

    private JPanel halaman(JTable tabel, JSpinner jumlah, String teksTombol,
                        java.awt.event.ActionListener aksi) {
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setRowHeight(24);
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(new JLabel("Jumlah:"));
        bawah.add(jumlah);
        JButton b = new JButton(teksTombol);
        b.addActionListener(aksi);
        bawah.add(b);

        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.add(new JScrollPane(tabel), BorderLayout.CENTER);
        p.add(bawah, BorderLayout.SOUTH);
        return p;
    }

    private static DefaultTableModel tabelModel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    private void beli() {
        int baris = beliTabel.getSelectedRow();
        if (baris < 0) { pesan.setText("Pilih barang yang mau dibeli dulu."); return; }
        pesan.setText(shop.buy(gm.getPlayer(), daftarBeli.get(baris), (Integer) beliJumlah.getValue()));
        refresh(baris, -1);
    }

    private void jual() {
        int baris = jualTabel.getSelectedRow();
        if (baris < 0) { pesan.setText("Pilih barang yang mau dijual dulu."); return; }
        pesan.setText(shop.sell(gm.getPlayer(), daftarJual.get(baris), (Integer) jualJumlah.getValue()));
        refresh(-1, baris);
    }

    public void refresh() { refresh(-1, -1); }

    private void refresh(int pilihBeli, int pilihJual) {
        Player p = gm.getPlayer();
        uang.setText("Uang: Rp " + p.getMoney());

        beliModel.setRowCount(0);
        daftarBeli.clear();
        for (Item i : shop.getBuyList()) {
            daftarBeli.add(i);
            beliModel.addRow(new Object[]{i.getName(), "Rp " + i.getBuyPrice(), p.getInventory().getQuantity(i)});
        }

        jualModel.setRowCount(0);
        daftarJual.clear();
        for (InventorySlot e : p.getInventory().getAll()) {
            if (e.getItem().getSellPrice() > 0) {
                daftarJual.add(e.getItem());
                jualModel.addRow(new Object[]{e.getItem().getName(), "Rp " + e.getItem().getSellPrice(), e.getQuantity()});
            }
        }
        if (pilihBeli >= 0 && pilihBeli < beliModel.getRowCount()) beliTabel.setRowSelectionInterval(pilihBeli, pilihBeli);
        if (pilihJual >= 0 && pilihJual < jualModel.getRowCount()) jualTabel.setRowSelectionInterval(pilihJual, pilihJual);
    }

    public static void showDialog(Component parent, GameManager gm) {
        Window w = SwingUtilities.getWindowAncestor(parent);
        JDialog d = new JDialog(w, "Toko Oliver", Dialog.ModalityType.APPLICATION_MODAL);
        d.setContentPane(new ShopPanel(gm));
        d.pack();
        d.setLocationRelativeTo(w);
        d.setVisible(true);
    }
}
