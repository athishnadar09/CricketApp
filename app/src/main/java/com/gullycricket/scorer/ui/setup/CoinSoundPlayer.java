package com.gullycricket.scorer.ui.setup;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;

public class CoinSoundPlayer {

    private static final int SAMPLE_RATE = 22050;

    public static void playFlipSound() {
        new Thread(() -> {
            try {
                // Bright metallic coin ping (~0.65s total with spin ring)
                double durationSec = 0.65;
                int numSamples = (int) (SAMPLE_RATE * durationSec);
                short[] samples = new short[numSamples];

                for (int i = 0; i < numSamples; i++) {
                    double t = (double) i / SAMPLE_RATE;
                    double env = Math.exp(-t * 5.2);
                    double ping = Math.sin(2.0 * Math.PI * 2450.0 * t) * 0.45
                            + Math.sin(2.0 * Math.PI * 3680.0 * t) * 0.30
                            + Math.sin(2.0 * Math.PI * 5120.0 * t) * 0.15;
                    // Subtle spinning shimmer modulation
                    double spin = 0.65 + 0.35 * Math.sin(2.0 * Math.PI * 16.0 * t);
                    double value = ping * env * spin * 0.65;
                    samples[i] = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, value * 32767));
                }

                playPcm(samples);
            } catch (Throwable ignored) {
                // Audio unavailable on device/emulator
            }
        }).start();
    }

    public static void playLandSound() {
        new Thread(() -> {
            try {
                // Soft metallic landing clink + reveal chime
                double durationSec = 0.35;
                int numSamples = (int) (SAMPLE_RATE * durationSec);
                short[] samples = new short[numSamples];

                for (int i = 0; i < numSamples; i++) {
                    double t = (double) i / SAMPLE_RATE;
                    double env1 = Math.exp(-t * 14.0);
                    double env2 = t > 0.08 ? Math.exp(-(t - 0.08) * 10.0) : 0.0;
                    double s1 = Math.sin(2.0 * Math.PI * 1320.0 * t) * env1 * 0.5;
                    double s2 = Math.sin(2.0 * Math.PI * 1760.0 * t) * env2 * 0.45;
                    double value = (s1 + s2) * 0.65;
                    samples[i] = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, value * 32767));
                }

                playPcm(samples);
            } catch (Throwable ignored) {
                // Audio unavailable on device/emulator
            }
        }).start();
    }

    private static void playPcm(short[] samples) {
        int bufferBytes = samples.length * 2;
        AudioTrack track = new AudioTrack.Builder()
                .setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build())
                .setAudioFormat(new AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build())
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(bufferBytes)
                .build();

        try {
            track.write(samples, 0, samples.length);
            track.play();
            long sleepMs = (samples.length * 1000L / SAMPLE_RATE) + 60L;
            Thread.sleep(sleepMs);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        } finally {
            try {
                track.stop();
            } catch (Throwable ignored) {
            }
            track.release();
        }
    }
}
