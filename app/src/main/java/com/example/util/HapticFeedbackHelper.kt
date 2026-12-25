package com.example.util

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.model.HapticStrength
import com.example.model.TurnDirection

class HapticFeedbackHelper(context: Context) {

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun performTurnFeedback(strength: HapticStrength, direction: TurnDirection) {
        if (strength == HapticStrength.OFF) return
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return

        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val effectId = when (strength) {
                    HapticStrength.CRISP -> when (direction) {
                        TurnDirection.NEXT -> VibrationEffect.EFFECT_CLICK
                        TurnDirection.PREV -> VibrationEffect.EFFECT_TICK
                        TurnDirection.EXTRA -> VibrationEffect.EFFECT_HEAVY_CLICK
                    }
                    HapticStrength.SOFT -> VibrationEffect.EFFECT_TICK
                    HapticStrength.OFF -> return
                }
                vib.vibrate(VibrationEffect.createPredefined(effectId))
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val durationMs = if (strength == HapticStrength.CRISP) 22L else 12L
                val amplitude = if (strength == HapticStrength.CRISP) 160 else 80
                vib.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(if (strength == HapticStrength.CRISP) 20L else 10L)
            }
        }
    }
}
