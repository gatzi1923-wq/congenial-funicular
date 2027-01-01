package com.nutrilearn.app

import com.nutrilearn.app.ui.components.CalorieRingGeometry
import com.nutrilearn.app.ui.components.DateStripMomentum
import com.nutrilearn.app.ui.components.RapidTapCounter
import com.nutrilearn.app.ui.sensors.ShakeJerkDetector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Commit3PhysicsAndShakeTest {

    @Test
    fun `shake detector ignores resting gravity and gentle walking`() {
        val detector = ShakeJerkDetector()
        // Resting phone (~1g on Z axis)
        assertFalse(detector.onSample(0f, 0f, 9.81f, 1_000L))
        assertFalse(detector.onSample(0.2f, 0.3f, 9.9f, 1_200L))
        // Gentle walking (~1.5g total -> ~0.5g excess)
        assertFalse(detector.onSample(5f, 10f, 9.8f, 1_400L))
        assertFalse(detector.onSample(-5f, -10f, 9.8f, 1_650L))
    }

    @Test
    fun `shake detector ignores a single bump and triggers on deliberate double jerk with cooldown`() {
        val detector = ShakeJerkDetector(
            jerkThresholdG = 2.3f,
            minPeakGapMs = 110L,
            doublePeakWindowMs = 650L,
            cooldownMs = 2_500L
        )
        // Single sharp bump (> 3.5g total -> > 2.5g excess) should NOT trigger alone
        assertFalse(detector.onSample(36f, 0f, 0f, 1_000L))
        // Immediate continuation of same bump (< 110ms) still should NOT trigger
        assertFalse(detector.onSample(36f, 0f, 0f, 1_050L))
        // Second distinct reversal 220ms later SHOULD trigger!
        assertTrue(detector.onSample(-36f, 0f, 0f, 1_220L))

        // Inside 2.5s cooldown -> must NOT re-trigger
        assertFalse(detector.onSample(38f, 0f, 0f, 2_000L))
        assertFalse(detector.onSample(-38f, 0f, 0f, 2_250L))

        // After cooldown expires -> triggers cleanly again
        assertFalse(detector.onSample(38f, 0f, 0f, 4_000L))
        assertTrue(detector.onSample(-38f, 0f, 0f, 4_200L))
    }

    @Test
    fun `calorie ring geometry splits base lap and smooth overflow lap`() {
        val half = CalorieRingGeometry.computeLaps(consumedKcal = 1000.0, targetKcal = 2000.0)
        assertEquals(0.5f, half.baseLap, 0.001f)
        assertEquals(0f, half.overflowLap, 0.001f)

        val exact = CalorieRingGeometry.computeLaps(consumedKcal = 2000.0, targetKcal = 2000.0)
        assertEquals(1f, exact.baseLap, 0.001f)
        assertEquals(0f, exact.overflowLap, 0.001f)

        val over = CalorieRingGeometry.computeLaps(consumedKcal = 2700.0, targetKcal = 2000.0)
        assertEquals(1f, over.baseLap, 0.001f)
        assertEquals(0.35f, over.overflowLap, 0.001f)

        val wayOver = CalorieRingGeometry.computeLaps(consumedKcal = 6000.0, targetKcal = 2000.0)
        assertEquals(1f, wayOver.baseLap, 0.001f)
        assertEquals(1f, wayOver.overflowLap, 0.001f)
    }

    @Test
    fun `date strip momentum projection projects velocity with d equals 0_998`() {
        val projected = DateStripMomentum.projectOffset(
            currentPx = 100f,
            velocityPxPerSecond = 200f,
            decelerationRate = 0.998f
        )
        // 100 + (200 / 1000) * (0.998 / 0.002) = 100 + 0.2 * 499 = 199.8
        assertEquals(199.8f, projected, 0.1f)
    }

    @Test
    fun `rapid tap counter fires strictly on 7 fast taps and respects session cooldown`() {
        val counter = RapidTapCounter(targetTaps = 7, windowMs = 2_400L, cooldownMs = 30_000L)
        for (i in 1..6) {
            assertFalse("Tap $i should not trigger yet", counter.registerTap(1_000L + i * 180L))
        }
        assertTrue("7th rapid tap must trigger", counter.registerTap(1_000L + 7 * 180L))

        // Immediately tapping 7 more times within cooldown should be suppressed
        for (i in 1..7) {
            assertFalse(counter.registerTap(5_000L + i * 150L))
        }

        // After 30s cooldown, 7 rapid taps trigger again
        for (i in 1..6) {
            assertFalse(counter.registerTap(40_000L + i * 150L))
        }
        assertTrue(counter.registerTap(40_000L + 7 * 150L))
    }
}
