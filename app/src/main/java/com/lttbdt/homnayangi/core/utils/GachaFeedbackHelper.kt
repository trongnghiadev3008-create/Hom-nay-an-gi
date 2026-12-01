package com.lttbdt.homnayangi.core.utils

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class GachaFeedbackHelper(context: Context) {

    var isSoundEnabled: Boolean = true

    private var toneGenerator: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_SYSTEM, 60)
    } catch (e: Exception) {
        null
    }

    @Suppress("DEPRECATION")
    private val vibrator: Vibrator? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager =
                context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    } catch (e: Exception) {
        null
    }

    /**
     * Called each time the horizontal loot box strip scrolls past 1 item slot.
     * Plays a crisp 15ms mechanical tick and triggers a subtle 12ms haptic pulse.
     */
    fun playTick() {
        if (isSoundEnabled) {
            try {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 15)
            } catch (_: Exception) {
            }
        }
        try {
            if (vibrator?.hasVibrator() == true) {
                vibrator.vibrate(VibrationEffect.createOneShot(12, 50))
            }
        } catch (_: Exception) {
        }
    }

    /**
     * Called immediately when the pointer stops at the winning dish and reveals the dialog.
     */
    fun playRevealWin(rarity: String) {
        val normalized = rarity.uppercase()
        val isHighRarity = normalized == "HUYỀN THOẠI" || normalized == "CỔ VẬT"

        if (isSoundEnabled) {
            try {
                if (isHighRarity) {
                    toneGenerator?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 260)
                } else {
                    toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 120)
                }
            } catch (_: Exception) {
            }
        }

        try {
            if (vibrator?.hasVibrator() == true) {
                if (isHighRarity) {
                    val timings = longArrayOf(0, 80, 60, 150)
                    vibrator.vibrate(VibrationEffect.createWaveform(timings, -1))
                } else {
                    vibrator.vibrate(VibrationEffect.createOneShot(60, VibrationEffect.DEFAULT_AMPLITUDE))
                }
            }
        } catch (_: Exception) {
        }
    }

    /**
     * Releases ToneGenerator native resources when leaving the screen.
     */
    fun release() {
        try {
            toneGenerator?.release()
        } catch (_: Exception) {
        } finally {
            toneGenerator = null
        }
    }
}
