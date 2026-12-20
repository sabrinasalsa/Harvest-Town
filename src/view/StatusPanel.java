package view;

import controller.GameManager;
import model.Player;

import javax.swing.*;
import java.awt.*;

/** Bar status di atas: nama, uang, hari, jam, map, dan indikator Save/Load di kanan. */
public class StatusPanel extends JPanel {
    private final GameManager gm;
    private final JLabel label = new JLabel();

    public StatusPanel(GameManager gm) {
        this.gm = gm;
        setLayout(new BorderLayout());
        setBackground(new Color(60, 45, 30));
        setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));

        label.setForeground(Color.WHITE);
        label.setFont(new Font("SansSerif", Font.BOLD, 14));
        add(label, BorderLayout.WEST);

        if (gm.getSaveManager() != null) {
            SaveIndicator indikator = new SaveIndicator();
            indikator.bind(gm.getSaveManager());
            add(indikator, BorderLayout.EAST);
        }
        refresh();
    }

    public void refresh() {
        Player p = gm.getPlayer();
        String teks = String.format("%s   |   Uang: Rp %d   |   Hari: %d   |   Jam: %02d:00   |   Map: %s",
                p.getName(), p.getMoney(), p.getDay(), p.getHour(), p.getCurrentMap());
        if (!teks.equals(label.getText())) label.setText(teks);
    }
}
