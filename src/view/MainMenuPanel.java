package view;

import controller.GameManager;
import controller.SaveManager;
import util.Assets;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;

/** Menu utama: ketik nama lalu Start (game baru), Load (dari database), atau Exit. */
public class MainMenuPanel extends JPanel {
    private final SaveManager saveManager;
    private final Consumer<GameManager> onGame;

    private final JTextField namaField = new JTextField(16);
    private final JButton startBtn = new JButton("Start");
    private final JButton loadBtn = new JButton("Load");
    private final JButton exitBtn = new JButton("Exit");
    private final JLabel pesan = new JLabel(" ", SwingConstants.CENTER);

    public MainMenuPanel(SaveManager saveManager, Consumer<GameManager> onGame, Runnable onExit) {
        this.saveManager = saveManager;
        this.onGame = onGame;
        setPreferredSize(new Dimension(768, 700));
        setLayout(new GridBagLayout());

        JLabel judul = new JLabel("Harvest Town", SwingConstants.CENTER);
        judul.setFont(new Font("Serif", Font.BOLD, 46));
        judul.setForeground(new Color(70, 40, 15));
        JLabel sub = new JLabel("Tales of the Valley", SwingConstants.CENTER);
        sub.setFont(new Font("Serif", Font.ITALIC, 22));
        sub.setForeground(new Color(70, 40, 15));

        JLabel sprite = new JLabel();
        BufferedImage img = Assets.get("player_down_0");
        if (img != null) sprite.setIcon(new ImageIcon(img.getScaledInstance(128, 128, Image.SCALE_FAST)));

        namaField.setHorizontalAlignment(JTextField.CENTER);
        namaField.setFont(new Font("SansSerif", Font.PLAIN, 18));
        for (JButton b : new JButton[]{startBtn, loadBtn, exitBtn}) {
            b.setFont(new Font("SansSerif", Font.BOLD, 16));
            b.setPreferredSize(new Dimension(220, 40));
        }
        pesan.setFont(new Font("SansSerif", Font.PLAIN, 13));
        pesan.setForeground(new Color(120, 20, 20));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.insets = new Insets(5, 0, 5, 0);
        c.gridy = 0; add(judul, c);
        c.gridy = 1; add(sub, c);
        c.gridy = 2; c.insets = new Insets(18, 0, 18, 0); add(sprite, c);
        c.insets = new Insets(5, 0, 5, 0);
        c.gridy = 3; add(new JLabel("Nama pemain:", SwingConstants.CENTER), c);
        c.gridy = 4; add(namaField, c);
        c.gridy = 5; add(startBtn, c);
        c.gridy = 6; add(loadBtn, c);
        c.gridy = 7; add(exitBtn, c);
        c.gridy = 8; c.insets = new Insets(14, 0, 0, 0); add(pesan, c);

        startBtn.addActionListener(e -> mulai());
        namaField.addActionListener(e -> mulai());          // tekan Enter = Start
        loadBtn.addActionListener(e -> muat());
        exitBtn.addActionListener(e -> onExit.run());
    }

    private String ambilNama() {
        String nama = namaField.getText().trim();
        if (nama.isEmpty()) { pesan.setText("Ketik nama pemain dulu."); return null; }
        if (nama.length() > 30) { pesan.setText("Nama maksimal 30 huruf."); return null; }
        return nama;
    }

    private void mulai() {
        String nama = ambilNama();
        if (nama == null) return;
        onGame.accept(new GameManager(nama));        // game baru
    }

    private void muat() {
        String nama = ambilNama();
        if (nama == null) return;
        atur(false);
        pesan.setForeground(new Color(40, 90, 40));
        pesan.setText("Memuat data " + nama + "...");

        saveManager.loadAsync(nama, hasil -> {       // dipanggil di EDT
            atur(true);
            if (hasil.game != null) {
                onGame.accept(hasil.game);
            } else {
                pesan.setForeground(new Color(120, 20, 20));
                pesan.setText(hasil.error);
            }
        });
    }

    private void atur(boolean aktif) {
        startBtn.setEnabled(aktif);
        loadBtn.setEnabled(aktif);
        namaField.setEnabled(aktif);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setPaint(new GradientPaint(0, 0, new Color(150, 210, 120), 0, getHeight(), new Color(235, 225, 170)));
        g.fillRect(0, 0, getWidth(), getHeight());
        BufferedImage rumput = Assets.get("tile_0");           // pinggiran rumput di bawah
        if (rumput != null) {
            for (int x = 0; x < getWidth(); x += 48) g.drawImage(rumput, x, getHeight() - 48, 48, 48, null);
        }
    }
}
