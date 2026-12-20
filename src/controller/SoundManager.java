package controller;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import java.util.Random;

/**
 * Sound effect synthesizer untuk aksi-aksi di dalam game.
 * Menggunakan sample rate 44.1 kHz dengan campuran harmonik,
 * envelope attack/decay, dan noise untuk efek natural.
 */
public final class SoundManager {
    private static final float SAMPLE_RATE = 44100f;
    private static final AudioFormat FORMAT = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
    private static final Random RNG = new Random();

    private SoundManager() {}

    public static void playChop() {
        playAsync(() -> {
            byte[] hit1 = synthWoodHit(170, 65, 90, 0.55);
            byte[] gap = silence(35);
            byte[] hit2 = synthWoodHit(145, 55, 110, 0.65);
            playBuffer(concat(hit1, gap, hit2));
        });
    }

    public static void playPick() {
        playAsync(() -> playBuffer(synthWarmTone(587.33, 880.0, 95, 0.32, 0.25)));
    }

    public static void playPlant() {
        playAsync(() -> playBuffer(synthWoodHit(190, 95, 85, 0.38)));
    }

    public static void playWater() {
        playAsync(() -> {
            byte[] splash = synthWaterSplash(140, 0.28);
            byte[] drop = synthWarmTone(520, 760, 65, 0.22, 0.15);
            playBuffer(concat(splash, drop));
        });
    }

    public static void playHarvest() {
        playAsync(() -> {
            byte[] n1 = synthWarmTone(523.25, 523.25, 70, 0.28, 0.35);  // C5
            byte[] n2 = synthWarmTone(659.25, 659.25, 70, 0.28, 0.35);  // E5
            byte[] n3 = synthWarmTone(783.99, 783.99, 75, 0.30, 0.35);  // G5
            byte[] n4 = synthWarmTone(1046.50, 1046.50, 150, 0.34, 0.30); // C6
            playBuffer(concat(n1, n2, n3, n4));
        });
    }

    public static void playTalk() {
        playAsync(() -> playBuffer(synthWarmTone(440, 510, 55, 0.20, 0.20)));
    }

    private static void playAsync(Runnable task) {
        Thread t = new Thread(task, "SFX-Player");
        t.setDaemon(true);
        t.start();
    }

    /** Nada hangat dengan harmonik ke-2 dan envelope attack cepat + exponential decay. */
    private static byte[] synthWarmTone(double startFreq, double endFreq, int durationMs,
                                        double volume, double harmonicMix) {
        int totalSamples = (int) (SAMPLE_RATE * durationMs / 1000.0);
        byte[] buffer = new byte[totalSamples * 2];
        double phase = 0.0;

        for (int i = 0; i < totalSamples; i++) {
            double progress = (double) i / totalSamples;
            double freq = startFreq + (endFreq - startFreq) * progress;
            double env = attackDecayEnvelope(progress, 0.08, 4.2);

            double fundamental = Math.sin(phase);
            double harmonic2 = Math.sin(phase * 2.0) * harmonicMix;
            double harmonic3 = Math.sin(phase * 3.0) * (harmonicMix * 0.35);
            double sample = (fundamental + harmonic2 + harmonic3) / (1.0 + harmonicMix * 1.35);

            writeSample(buffer, i, sample * volume * env);
            phase += 2.0 * Math.PI * freq / SAMPLE_RATE;
        }
        return buffer;
    }

    /** Pukulan kayu/tanah: nada rendah cepat turun + sedikit noise terfilter. */
    private static byte[] synthWoodHit(double startFreq, double endFreq, int durationMs, double volume) {
        int totalSamples = (int) (SAMPLE_RATE * durationMs / 1000.0);
        byte[] buffer = new byte[totalSamples * 2];
        double phase = 0.0;
        double lastNoise = 0.0;

        for (int i = 0; i < totalSamples; i++) {
            double progress = (double) i / totalSamples;
            double freq = startFreq + (endFreq - startFreq) * Math.sqrt(progress);
            double env = attackDecayEnvelope(progress, 0.04, 6.5);

            double tone = Math.sin(phase) * 0.75 + Math.sin(phase * 2.0) * 0.25;
            double rawNoise = (RNG.nextDouble() * 2.0 - 1.0);
            lastNoise = lastNoise * 0.7 + rawNoise * 0.3; // low-pass sederhana
            double noiseEnv = Math.exp(-12.0 * progress);

            double sample = tone * env + lastNoise * 0.45 * noiseEnv;
            writeSample(buffer, i, sample * volume);
            phase += 2.0 * Math.PI * freq / SAMPLE_RATE;
        }
        return buffer;
    }

    /** Efek percikan air: noise lembut + modulasi frekuensi naik-turun. */
    private static byte[] synthWaterSplash(int durationMs, double volume) {
        int totalSamples = (int) (SAMPLE_RATE * durationMs / 1000.0);
        byte[] buffer = new byte[totalSamples * 2];
        double lastNoise = 0.0;
        double phase = 0.0;

        for (int i = 0; i < totalSamples; i++) {
            double progress = (double) i / totalSamples;
            double env = attackDecayEnvelope(progress, 0.12, 4.0);

            double rawNoise = RNG.nextDouble() * 2.0 - 1.0;
            lastNoise = lastNoise * 0.55 + rawNoise * 0.45;
            double bubbleFreq = 380 + 240 * Math.sin(progress * Math.PI * 2.0);
            double bubble = Math.sin(phase) * 0.35;

            writeSample(buffer, i, (lastNoise * 0.65 + bubble) * volume * env);
            phase += 2.0 * Math.PI * bubbleFreq / SAMPLE_RATE;
        }
        return buffer;
    }

    private static double attackDecayEnvelope(double progress, double attackFrac, double decayRate) {
        if (progress < attackFrac) {
            return progress / attackFrac;
        }
        double decayProgress = (progress - attackFrac) / (1.0 - attackFrac);
        return Math.exp(-decayRate * decayProgress);
    }

    private static void writeSample(byte[] buffer, int index, double sample) {
        double clamped = Math.max(-1.0, Math.min(1.0, sample));
        short val = (short) (clamped * Short.MAX_VALUE);
        buffer[2 * index] = (byte) (val & 0xFF);
        buffer[2 * index + 1] = (byte) ((val >> 8) & 0xFF);
    }

    private static byte[] silence(int durationMs) {
        int totalSamples = (int) (SAMPLE_RATE * durationMs / 1000.0);
        return new byte[totalSamples * 2];
    }

    private static byte[] concat(byte[]... parts) {
        int totalLen = 0;
        for (byte[] p : parts) totalLen += p.length;
        byte[] out = new byte[totalLen];
        int pos = 0;
        for (byte[] p : parts) {
            System.arraycopy(p, 0, out, pos, p.length);
            pos += p.length;
        }
        return out;
    }

    private static void playBuffer(byte[] buffer) {
        try (SourceDataLine line = AudioSystem.getSourceDataLine(FORMAT)) {
            line.open(FORMAT, buffer.length);
            line.start();
            line.write(buffer, 0, buffer.length);
            line.drain();
        } catch (Exception ignored) {
        }
    }
}
