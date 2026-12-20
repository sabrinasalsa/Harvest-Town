package thread;

import controller.GameManager;
import model.Player;


public class DayCycleThread extends Thread {
    public static final int END_HOUR = 22;

    private final GameManager gm;
    private final long hourMillis;                 // lama 1 jam game (milidetik)
    private volatile boolean running = true;
    private volatile boolean paused = false;

    public DayCycleThread(GameManager gm) { this(gm, 2500); }   // 1 hari game = sekitar 40 detik

    public DayCycleThread(GameManager gm, long hourMillis) {
        super("DayCycleThread");
        this.gm = gm;
        this.hourMillis = hourMillis;
    }

    @Override
    public void run() {
        while (running) {
            try {
                Thread.sleep(hourMillis);
            } catch (InterruptedException e) {
                return;
            }
            if (paused) continue;

            Player p = gm.getPlayer();
            int jamBaru = p.getHour() + 1;
            if (jamBaru >= END_HOUR) {
                gm.advanceDay();          // hari berganti, jam kembali 06:00
            } else {
                p.setHour(jamBaru);
            }
        }
    }

    public void setPaused(boolean p) { paused = p; }
    public void stopThread() { running = false; interrupt(); }
}
