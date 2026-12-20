import controller.GameManager;
import controller.SaveManager;
import thread.DayCycleThread;
import thread.GameLoopThread;
import view.FarmingPanel;
import view.ForestPanel;
import view.GamePanel;
import view.MainMenuPanel;
import view.StatusPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SaveManager saveManager = new SaveManager();
            JFrame frame = new JFrame("Harvest Town: Tales of the Valley");
            Runnable[] hentikanThread = {() -> { }};    

            MainMenuPanel menu = new MainMenuPanel(saveManager,
                    gm -> mulaiGame(frame, saveManager, gm, hentikanThread),
                    () -> frame.dispatchEvent(new WindowEvent(frame, WindowEvent.WINDOW_CLOSING)));

            frame.setContentPane(menu);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.addWindowListener(new WindowAdapter() {
                @Override public void windowClosing(WindowEvent e) {
                    hentikanThread[0].run();
                    saveManager.shutdown();             
                }
            });
            frame.setVisible(true);
        });
    }

    private static void mulaiGame(JFrame frame, SaveManager sm, GameManager gm, Runnable[] hentikanThread) {
        gm.setSaveManager(sm);

        GamePanel gamePanel = new GamePanel(gm);
        Runnable onExitInGame = () -> {
            String[] options = {"Save & Exit", "Exit", "Cancel"};
            int choice = JOptionPane.showOptionDialog(
                    frame,
                    "Keluar dari game?",
                    "Exit Game",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[0]
            );
            if (choice == 0) {
                gm.saveGame();
                frame.dispatchEvent(new WindowEvent(frame, WindowEvent.WINDOW_CLOSING));
            } else if (choice == 1) {
                frame.dispatchEvent(new WindowEvent(frame, WindowEvent.WINDOW_CLOSING));
            } else {
                gamePanel.requestFocusInWindow();
            }
        };
        gamePanel.setOnExit(onExitInGame);
        StatusPanel statusPanel = new StatusPanel(gm, onExitInGame);
        ForestPanel forestPanel = new ForestPanel(gm);
        FarmingPanel farmingPanel = new FarmingPanel(gm, gamePanel);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(statusPanel, BorderLayout.NORTH);
        atas.add(forestPanel, BorderLayout.SOUTH);

        JPanel isi = new JPanel(new BorderLayout());
        isi.add(atas, BorderLayout.NORTH);
        isi.add(gamePanel, BorderLayout.CENTER);
        isi.add(farmingPanel, BorderLayout.SOUTH);

        frame.setContentPane(isi);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.revalidate();
        frame.repaint();
        gamePanel.requestFocusInWindow();

        GameLoopThread loop = new GameLoopThread(gamePanel, statusPanel, farmingPanel, forestPanel);
        loop.setDaemon(true);
        loop.start();

        DayCycleThread hari = new DayCycleThread(gm);
        hari.setDaemon(true);
        hari.start();

        hentikanThread[0] = () -> { loop.stopLoop(); hari.stopThread(); };
    }
}
