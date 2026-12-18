package com.merg.diceroller.haptic;

import android.content.Context;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;

public final class DiceHapticFeedback {
    private static final long[] SETTLE_TIMINGS = {0L, 32L, 24L, 20L};
    private static final int[] SETTLE_AMPLITUDES = {0, 180, 0, 105};

    private final Vibrator vibrator;

    public DiceHapticFeedback(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibratorManager manager = context.getSystemService(VibratorManager.class);
            vibrator = manager == null ? null : manager.getDefaultVibrator();
        } else {
            vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        }
    }

    public void playSettle() {
        if (vibrator == null || !vibrator.hasVibrator()) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            VibrationEffect effect = vibrator.hasAmplitudeControl()
                    ? VibrationEffect.createWaveform(SETTLE_TIMINGS, SETTLE_AMPLITUDES, -1)
                    : VibrationEffect.createWaveform(SETTLE_TIMINGS, -1);
            vibrator.vibrate(effect);
        } else {
            vibrator.vibrate(SETTLE_TIMINGS, -1);
        }
    }

    public void cancel() {
        if (vibrator != null) vibrator.cancel();
    }
}
