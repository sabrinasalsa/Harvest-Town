package view;

import controller.GameManager;
import model.Player;

import javax.swing.*;
import java.awt.*;

public class StatusPanel extends JPanel {
    private final GameManager gm;
    private final JLabel label = new JLabel();

    public StatusPanel(GameManager gm) {
        this(gm, null);
    }

    public StatusPanel(GameManager gm, Runnable onExit) {
        this.gm = gm;
        setLayout(new BorderLayout());
        setBackground(new Color(60, 45, 30));
        setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));

        label.setForeground(Color.WHITE);
        label.setFont(new Font("SansSerif", Font.BOLD, 14));
        add(label, BorderLayout.WEST);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightPanel.setOpaque(false);

        if (gm.getSaveManager() != null) {
            SaveIndicator indikator = new SaveIndicator();
            indikator.bind(gm.getSaveManager());
            rightPanel.add(indikator);
        }

        if (onExit != null) {
            JButton exitBtn = new JButton("Exit");
            exitBtn.setFocusable(false);
            exitBtn.setBackground(new Color(160, 60, 50));
            exitBtn.setForeground(Color.WHITE);
            exitBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
            exitBtn.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
            exitBtn.addActionListener(e -> onExit.run());
            rightPanel.add(exitBtn);
        }

        add(rightPanel, BorderLayout.EAST);
        refresh();
    }

    public void refresh() {
        Player p = gm.getPlayer();
        String teks = String.format("%s   |   Uang: Rp %d   |   Hari: %d   |   Jam: %02d:00   |   Map: %s",
                p.getName(), p.getMoney(), p.getDay(), p.getHour(), p.getCurrentMap());
        if (!teks.equals(label.getText())) label.setText(teks);
    }
}
