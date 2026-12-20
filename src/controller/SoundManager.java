package controller;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

public final class SoundManager {
    private static final float SAMPLE_RATE = 22050f;
    private static final AudioFormat FORMAT = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);

    private SoundManager() {}

    public static void playChop() {
        playAsync(() -> {
            playTone(180, 90, 55, 0.55);
            sleep(30);
            playTone(140, 70, 70, 0.65);
        });
    }

    public static void playPick() {
        playAsync(() -> playTone(520, 780, 75, 0.35));
    }

    public static void playPlant() {
        playAsync(() -> playTone(220, 140, 80, 0.4));
    }
    public static void playWater() {
        playAsync(() -> {
            playTone(420, 620, 60, 0.25);
            playTone(620, 480, 80, 0.25);
        });
    }

    public static void playHarvest() {
        playAsync(() -> {
            playTone(523, 523, 65, 0.35);
            playTone(659, 659, 65, 0.35);
            playTone(784, 784, 110, 0.4);
        });
    }

    public static void playTalk() {
        playAsync(() -> playTone(440, 520, 55, 0.25));
    }

    private static void playAsync(Runnable task) {
        Thread t = new Thread(task, "SFX-Player");
        t.setDaemon(true);
        t.start();
    }

    private static void playTone(double startFreq, double endFreq, int durationMs, double volume) {
        int totalSamples = (int) (SAMPLE_RATE * durationMs / 1000.0);
        byte[] buffer = new byte[totalSamples * 2];

        double phase = 0.0;
        for (int i = 0; i < totalSamples; i++) {
            double progress = (double) i / totalSamples;
            double freq = startFreq + (endFreq - startFreq) * progress;
            double envelope = Math.sin(Math.PI * progress); 
            double sample = Math.sin(phase) * volume * envelope;
            phase += 2.0 * Math.PI * freq / SAMPLE_RATE;

            short val = (short) (sample * Short.MAX_VALUE);
            buffer[2 * i] = (byte) (val & 0xFF);
            buffer[2 * i + 1] = (byte) ((val >> 8) & 0xFF);
        }

        try (SourceDataLine line = AudioSystem.getSourceDataLine(FORMAT)) {
            line.open(FORMAT, buffer.length);
            line.start();
            line.write(buffer, 0, buffer.length);
            line.drain();
        } catch (Exception ignored) {
            
        }
    }

    private static void sleep(int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }
}
