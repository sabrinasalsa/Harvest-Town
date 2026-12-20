package view;

import controller.GameManager;
import model.Item;
import model.Tanaman;

import javax.swing.*;
import java.awt.*;

/** Panel bawah: pilih benih, akhiri hari, simpan/muat lahan, dan pesan aksi. */
public class FarmingPanel extends JPanel {
    private static final String[] JENIS = {"PADI", "JAGUNG", "TOMAT"};

    private final GameManager gm;
    private final GamePanel gamePanel;
    private final JToggleButton[] seedButtons = new JToggleButton[JENIS.length];   // urutan sama dengan JENIS
    private final JLabel message = new JLabel(" ");

    public FarmingPanel(GameManager gm, GamePanel gamePanel) {
        this.gm = gm;
        this.gamePanel = gamePanel;
        setLayout(new BorderLayout());
        setBackground(new Color(235, 225, 200));

        JPanel baris = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        baris.setOpaque(false);
        baris.add(new JLabel("Benih (tombol 1/2/3):"));

        ButtonGroup group = new ButtonGroup();
        for (int i = 0; i < JENIS.length; i++) {
            String jenis = JENIS[i];
            JToggleButton b = new JToggleButton(Tanaman.create(jenis, 0).getSeedName());
            b.setFocusable(false);                       // supaya fokus tetap di GamePanel
            b.addActionListener(e -> { gm.selectCrop(jenis); gamePanel.requestFocusInWindow(); });
            group.add(b);
            seedButtons[i] = b;
            baris.add(b);
        }

        JPanel baris2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        baris2.setOpaque(false);
        baris2.add(tombol("Akhiri Hari (N)", () -> gm.advanceDay()));
        baris2.add(tombol("Inventori (I)", () -> InventoryPanel.showDialog(this, gm)));
        baris2.add(tombol("Quest (Q)", () -> QuestPanel.showDialog(this, gm)));
        baris2.add(tombol("Simpan Game (F5)", gm::saveGame));   // asinkron lewat SaveManager

        message.setBorder(BorderFactory.createEmptyBorder(2, 10, 6, 10));
        JPanel atas = new JPanel(new GridLayout(2, 1));
        atas.setOpaque(false);
        atas.add(baris);
        atas.add(baris2);
        add(atas, BorderLayout.NORTH);
        add(message, BorderLayout.SOUTH);
        refresh();
    }

    private JButton tombol(String teks, Runnable aksi) {
        JButton b = new JButton(teks);
        b.setFocusable(false);
        b.addActionListener(e -> { aksi.run(); gamePanel.requestFocusInWindow(); });
        return b;
    }

    /** Dipanggil game loop lewat invokeLater. */
    public void refresh() {
        String dipilih = gm.getPlayer().getSelectedCrop();
        for (int i = 0; i < JENIS.length; i++) {
            String jenis = JENIS[i];
            JToggleButton b = seedButtons[i];
            String nama = Tanaman.create(jenis, 0).getSeedName();
            int jumlah = gm.getPlayer().getInventory().getQuantity(new Item(nama));
            String teks = nama + " (" + jumlah + ")";
            if (!teks.equals(b.getText())) b.setText(teks);
            if (b.isSelected() != jenis.equals(dipilih)) b.setSelected(jenis.equals(dipilih));
        }
        String pesan = gm.getMessage();
        if (!pesan.equals(message.getText())) message.setText(pesan);
    }
}
