package com.nutrilearn.app.domain.util

import java.util.concurrent.ConcurrentHashMap

/**
 * Lightweight idempotency / deduplication guard protecting non-idempotent actions
 * (meal submission, barcode auto-add, AI recipe/vision requests) against accidental rapid double-taps.
 */
class ActionIdempotencyGuard(
    private val clockMillis: () -> Long = { System.currentTimeMillis() }
) {
    private val inFlightKeys = ConcurrentHashMap.newKeySet<String>()
    private val lastCompletedAt = ConcurrentHashMap<String, Long>()

    fun tryAcquire(key: String, dedupeWindowMs: Long = 1_500L): Boolean {
        val now = clockMillis()
        val prev = lastCompletedAt[key]
        if (prev != null && (now - prev) < dedupeWindowMs) {
            return false
        }
        return inFlightKeys.add(key)
    }

    fun markCompleted(key: String) {
        lastCompletedAt[key] = clockMillis()
        inFlightKeys.remove(key)
    }

    fun releaseOnError(key: String) {
        inFlightKeys.remove(key)
    }

    suspend fun <T> runIdempotent(
        key: String,
        dedupeWindowMs: Long = 1_500L,
        block: suspend () -> T
    ): T? {
        if (!tryAcquire(key, dedupeWindowMs)) return null
        return try {
            val result = block()
            markCompleted(key)
            result
        } catch (t: Throwable) {
            releaseOnError(key)
            throw t
        }
    }
}
