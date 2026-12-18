package com.merg.diceroller.sound;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.os.Handler;
import android.os.Looper;

public final class SoundEffectPlayer {
    private static final int SAMPLE_RATE = 22050;
    private static final int DURATION_MS = 190;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable releaseRunnable = this::releaseCurrent;
    private AudioTrack currentTrack;

    public void playRoll() {
        stop();
        int samples = SAMPLE_RATE * DURATION_MS / 1000;
        short[] data = new short[samples];
        int noiseState = 0x6D2B79F5;
        for (int i = 0; i < samples; i++) {
            noiseState ^= noiseState << 13;
            noiseState ^= noiseState >>> 17;
            noiseState ^= noiseState << 5;
            double noise = ((noiseState & 0xffff) / 32768.0) - 1.0;
            double timeMs = i * 1000.0 / SAMPLE_RATE;
            double impact = pulse(timeMs, 8.0, 13.0)
                    + 0.72 * pulse(timeMs, 62.0, 17.0)
                    + 0.48 * pulse(timeMs, 122.0, 22.0);
            double body = Math.sin(2.0 * Math.PI * i * 118.0 / SAMPLE_RATE) * 0.18;
            data[i] = (short) ((noise * 0.72 + body) * impact * 0.22 * Short.MAX_VALUE);
        }
        currentTrack = new AudioTrack.Builder()
                .setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                .setAudioFormat(new AudioFormat.Builder().setSampleRate(SAMPLE_RATE).setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                .setBufferSizeInBytes(data.length * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build();
        currentTrack.write(data, 0, data.length);
        currentTrack.play();
        handler.postDelayed(releaseRunnable, DURATION_MS + 80L);
    }

    public void stop() {
        handler.removeCallbacks(releaseRunnable);
        releaseCurrent();
    }

    public void release() {
        stop();
    }

    private void releaseCurrent() {
        AudioTrack track = currentTrack;
        currentTrack = null;
        if (track == null) return;
        try {
            track.stop();
        } catch (IllegalStateException ignored) {
        }
        track.release();
    }

    private static double pulse(double timeMs, double centerMs, double decayMs) {
        if (timeMs < centerMs) return 0.0;
        return Math.exp(-(timeMs - centerMs) / decayMs);
    }
}
