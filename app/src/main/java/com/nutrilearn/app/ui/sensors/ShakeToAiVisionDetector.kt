package com.nutrilearn.app.ui.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Pure, deterministic accelerometer jerk detector for "Shake for AI Photo".
 *
 * Calibrated to reject normal walking, scrolling, or single pocket bumps while firing reliably
 * on a deliberate medium-firm double shake:
 * - Each peak must exceed [jerkThresholdG] (linear excess over 1g gravity).
 * - Two distinct peaks must occur at least [minPeakGapMs] apart and within [doublePeakWindowMs].
 * - Enforces a [cooldownMs] lockout after triggering.
 */
class ShakeJerkDetector(
    private val jerkThresholdG: Float = 2.3f,
    private val minPeakGapMs: Long = 110L,
    private val doublePeakWindowMs: Long = 650L,
    private val cooldownMs: Long = 2_500L
) {
    private var firstPeakMs: Long? = null
    private var lastTriggerMs: Long = Long.MIN_VALUE

    fun onSample(ax: Float, ay: Float, az: Float, timestampMs: Long): Boolean {
        val gForce = sqrt(ax * ax + ay * ay + az * az) / GRAVITY_EARTH
        val linearExcessG = abs(gForce - 1.0f)
        if (linearExcessG < jerkThresholdG) {
            firstPeakMs?.let { first ->
                if (timestampMs - first > doublePeakWindowMs) {
                    firstPeakMs = null
                }
            }
            return false
        }

        if (lastTriggerMs != Long.MIN_VALUE && (timestampMs - lastTriggerMs) < cooldownMs) {
            return false
        }

        val first = firstPeakMs
        if (first == null || (timestampMs - first) > doublePeakWindowMs) {
            firstPeakMs = timestampMs
            return false
        }

        if ((timestampMs - first) < minPeakGapMs) {
            // Still part of the same single bump/spike — ignore until distinct reversal
            return false
        }

        firstPeakMs = null
        lastTriggerMs = timestampMs
        return true
    }

    fun reset() {
        firstPeakMs = null
    }

    companion object {
        private const val GRAVITY_EARTH = 9.80665f
    }
}

/**
 * Foreground lifecycle-aware accelerometer hook for opening AI Meal Vision on a gentle shake.
 * Automatically unregisters on ON_PAUSE / backgrounding to preserve battery and is suppressed
 * whenever [suppressed] is true (e.g. already inside Camera / AI Vision / Barcode Scanner).
 */
@Composable
fun ShakeToAiVisionEffect(
    enabled: Boolean,
    suppressed: Boolean,
    onShakeTriggered: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptic = LocalHapticFeedback.current
    val currentOnTrigger by rememberUpdatedState(onShakeTriggered)
    val detector = remember { ShakeJerkDetector() }

    DisposableEffect(enabled, suppressed, lifecycleOwner, context) {
        if (!enabled || suppressed) {
            detector.reset()
            return@DisposableEffect onDispose {}
        }

        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (sensorManager == null || accelerometer == null) {
            return@DisposableEffect onDispose {}
        }

        var isRegistered = false

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.values.size < 3) return
                val nowMs = System.currentTimeMillis()
                if (detector.onSample(event.values[0], event.values[1], event.values[2], nowMs)) {
                    performQuickRattleHaptic(context) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    currentOnTrigger()
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        fun registerIfNeeded() {
            if (!isRegistered) {
                detector.reset()
                isRegistered = sensorManager.registerListener(
                    listener,
                    accelerometer,
                    SensorManager.SENSOR_DELAY_UI
                )
            }
        }

        fun unregisterIfNeeded() {
            if (isRegistered) {
                sensorManager.unregisterListener(listener)
                isRegistered = false
                detector.reset()
            }
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> registerIfNeeded()
                Lifecycle.Event.ON_PAUSE,
                Lifecycle.Event.ON_STOP -> unregisterIfNeeded()
                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            registerIfNeeded()
        }

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            unregisterIfNeeded()
        }
    }
}

private fun performQuickRattleHaptic(
    context: Context,
    fallback: () -> Unit
) {
    val vibrated = runCatching {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (vibrator != null && vibrator.hasVibrator()) {
            val pattern = longArrayOf(0L, 18L, 38L, 26L)
            val amplitudes = intArrayOf(0, 140, 0, 210)
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, amplitudes, -1))
            true
        } else {
            false
        }
    }.getOrDefault(false)

    if (!vibrated) {
        fallback()
    }
}
