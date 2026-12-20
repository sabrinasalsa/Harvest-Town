package thread;

import view.FarmingPanel;
import view.ForestPanel;
import view.GamePanel;
import view.StatusPanel;

import javax.swing.SwingUtilities;
import java.util.concurrent.atomic.AtomicBoolean;


public class GameLoopThread extends Thread {
    private final GamePanel gamePanel;
    private final StatusPanel statusPanel;
    private final FarmingPanel farmingPanel;
    private final ForestPanel forestPanel;
    private volatile boolean running = true;
    private final AtomicBoolean pending = new AtomicBoolean(false);

    public GameLoopThread(GamePanel g, StatusPanel s, FarmingPanel f, ForestPanel fo) {
        super("GameLoopThread");
        this.gamePanel = g;
        this.statusPanel = s;
        this.farmingPanel = f;
        this.forestPanel = fo;
    }

    @Override
    public void run() {
        while (running) {
            // jangan menumpuk tugas jika GUI masih sibuk
            if (pending.compareAndSet(false, true)) {
                SwingUtilities.invokeLater(() -> {
                    try {
                        gamePanel.update();
                        gamePanel.repaint();
                        statusPanel.refresh();
                        farmingPanel.refresh();
                        forestPanel.refresh();
                    } finally {
                        pending.set(false);
                    }
                });
            }
            try {
                Thread.sleep(16);
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    public void stopLoop() { running = false; interrupt(); }
}
