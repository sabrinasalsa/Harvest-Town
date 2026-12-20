package view;

import controller.SaveManager;

import javax.swing.*;
import java.awt.*;

/** Label kecil indikator Save/Load: oranye saat proses, hijau saat sukses, merah saat gagal. */
public class SaveIndicator extends JLabel implements SaveManager.Listener {
    private final Timer hapus = new Timer(4000, e -> setText(" "));

    public SaveIndicator() {
        super(" ");
        setFont(new Font("SansSerif", Font.BOLD, 13));
        hapus.setRepeats(false);
    }

    public void bind(SaveManager sm) { sm.setListener(this); }

    /** Dipanggil SaveManager di EDT. */
    @Override
    public void onStatus(SaveManager.Status status, String text) {
        switch (status) {
            case BUSY:  setForeground(new Color(255, 190, 80)); break;
            case OK:    setForeground(new Color(140, 230, 140)); break;
            default:    setForeground(new Color(255, 120, 120)); break;
        }
        setText("\u25CF " + text);
        hapus.stop();
        if (status != SaveManager.Status.BUSY) hapus.restart();   // pesan hilang sendiri setelah 4 detik
    }
}
