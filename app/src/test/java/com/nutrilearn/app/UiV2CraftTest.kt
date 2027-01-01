package com.nutrilearn.app

import com.nutrilearn.app.domain.util.ActionIdempotencyGuard
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UiV2CraftTest {

    @Test
    fun idempotencyGuardBlocksRapidDoubleTapAndAllowsRetryAfterWindow() = runBlocking {
        var now = 10_000L
        val guard = ActionIdempotencyGuard(clockMillis = { now })

        var executions = 0
        val first = guard.runIdempotent("log_meal_1", dedupeWindowMs = 1_500L) {
            executions++
            "ok"
        }
        assertEquals("ok", first)
        assertEquals(1, executions)

        // Rapid double-tap 200ms later is blocked
        now += 200L
        val duplicate = guard.runIdempotent("log_meal_1", dedupeWindowMs = 1_500L) {
            executions++
            "duplicate"
        }
        assertNull(duplicate)
        assertEquals(1, executions)

        // Distinct key executes immediately
        val other = guard.runIdempotent("log_meal_2", dedupeWindowMs = 1_500L) {
            executions++
            "other"
        }
        assertEquals("other", other)
        assertEquals(2, executions)

        // Same key succeeds once deduplication window has elapsed
        now += 1_500L
        val retry = guard.runIdempotent("log_meal_1", dedupeWindowMs = 1_500L) {
            executions++
            "ok2"
        }
        assertEquals("ok2", retry)
        assertEquals(3, executions)
    }

    @Test
    fun idempotencyGuardReleasesKeyImmediatelyOnFailure() {
        var now = 5_000L
        val guard = ActionIdempotencyGuard(clockMillis = { now })

        assertTrue(guard.tryAcquire("ai_recipe", dedupeWindowMs = 2_000L))
        assertFalse(guard.tryAcquire("ai_recipe", dedupeWindowMs = 2_000L))

        guard.releaseOnError("ai_recipe")
        assertTrue(guard.tryAcquire("ai_recipe", dedupeWindowMs = 2_000L))
    }
}
