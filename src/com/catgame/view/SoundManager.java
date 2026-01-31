package com.catgame.view;

import javax.sound.sampled.*;

public class SoundManager {

    public static void playStep() {
        playTone(600, 50, 0.1);
    }

    public static void playPush() {
        playTone(150, 200, 0.3);
    }

    public static void playSplash() {
        new Thread(() -> {
            try {
                AudioFormat format = new AudioFormat(44100, 8, 1, true, true);
                SourceDataLine line = AudioSystem.getSourceDataLine(format);
                line.open(format);
                line.start();
                byte[] buffer = new byte[44100 / 2]; // 0.5 sec
                for (int i = 0; i < buffer.length; i++) {
                    buffer[i] = (byte) (Math.random() * 100); // Noise
                }
                line.write(buffer, 0, buffer.length);
                line.drain();
                line.close();
            } catch (Exception e) {}
        }).start();
    }

    public static void playWin() {
        new Thread(() -> {
            try {
                playToneBlocking(523, 200, 0.3); // C
                playToneBlocking(659, 200, 0.3); // E
                playToneBlocking(784, 400, 0.3); // G
            } catch (Exception e) {}
        }).start();
    }

    private static void playTone(int freq, int durationMs, double vol) {
        new Thread(() -> playToneBlocking(freq, durationMs, vol)).start();
    }

    private static void playToneBlocking(int freq, int durationMs, double vol) {
        try {
            float rate = 44100;
            byte[] buf = new byte[1];
            AudioFormat format = new AudioFormat(rate, 8, 1, true, false);
            SourceDataLine sdl = AudioSystem.getSourceDataLine(format);
            sdl.open(format);
            sdl.start();
            for (int i = 0; i < durationMs * (rate / 1000); i++) {
                double angle = i / (rate / freq) * 2.0 * Math.PI;
                buf[0] = (byte) (Math.sin(angle) * 127.0 * vol);
                sdl.write(buf, 0, 1);
            }
            sdl.drain();
            sdl.stop();
            sdl.close();
        } catch (Exception e) {}
    }
}
