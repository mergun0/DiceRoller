package com.merg.diceroller.sound;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.Handler;
import android.os.Looper;
import com.merg.diceroller.R;

public final class SoundEffectPlayer {
    public static final long SOUND_DURATION_MS = 697L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable playRunnable = this::playLoadedSound;
    private SoundPool soundPool;
    private int soundId;
    private int streamId;
    private boolean loaded;

    public SoundEffectPlayer(Context context) {
        AudioAttributes attributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        soundPool = new SoundPool.Builder()
                .setMaxStreams(1)
                .setAudioAttributes(attributes)
                .build();
        soundPool.setOnLoadCompleteListener((pool, sampleId, status) ->
                loaded = sampleId == soundId && status == 0);
        soundId = soundPool.load(context, R.raw.dice_roll, 1);
    }

    public void scheduleRoll(long delayMs) {
        stop();
        handler.postDelayed(playRunnable, Math.max(0L, delayMs));
    }

    public void stop() {
        handler.removeCallbacks(playRunnable);
        if (soundPool != null && streamId != 0) {
            soundPool.stop(streamId);
            streamId = 0;
        }
    }

    public void release() {
        stop();
        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }
        loaded = false;
    }

    private void playLoadedSound() {
        if (soundPool == null || !loaded) return;
        streamId = soundPool.play(soundId, 0.82f, 0.82f, 1, 0, 1f);
    }
}
