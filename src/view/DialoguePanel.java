package view;

import model.NPC;
import util.Assets;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class DialoguePanel extends JPanel {

    public DialoguePanel(NPC npc, String teks, Runnable aksiTutup, Runnable aksiToko) {
        setLayout(new BorderLayout(12, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        BufferedImage img = Assets.get("npc_" + npc.getName().toLowerCase());
        if (img != null) {
            JLabel potret = new JLabel(new ImageIcon(img.getScaledInstance(96, 96, Image.SCALE_FAST)));
            potret.setVerticalAlignment(SwingConstants.TOP);
            add(potret, BorderLayout.WEST);
        }

        JTextArea isi = new JTextArea(teks);
        isi.setEditable(false);
        isi.setLineWrap(true);
        isi.setWrapStyleWord(true);
        isi.setFont(new Font("SansSerif", Font.PLAIN, 14));
        isi.setBackground(getBackground());
        isi.setPreferredSize(new Dimension(300, 110));
        add(isi, BorderLayout.CENTER);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        if (aksiToko != null) {
            JButton toko = new JButton("Buka Toko");
            toko.addActionListener(e -> aksiToko.run());
            tombol.add(toko);
        }
        JButton tutup = new JButton("Tutup");
        tutup.addActionListener(e -> aksiTutup.run());
        tombol.add(tutup);
        add(tombol, BorderLayout.SOUTH);
    }

    public static void show(Component parent, NPC npc, String teks, Runnable onToko) {
        Window w = SwingUtilities.getWindowAncestor(parent);
        JDialog d = new JDialog(w, npc.getName(), Dialog.ModalityType.APPLICATION_MODAL);
        boolean[] bukaToko = {false};

        DialoguePanel panel = new DialoguePanel(npc, teks, d::dispose,
                onToko == null ? null : () -> { bukaToko[0] = true; d.dispose(); });
        d.setContentPane(panel);
        d.pack();
        d.setLocationRelativeTo(w);
        d.setVisible(true);                 

        if (bukaToko[0]) onToko.run();      
    }
}
