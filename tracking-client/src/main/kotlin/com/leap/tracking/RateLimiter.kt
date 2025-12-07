package com.leap.tracking

import java.util.concurrent.atomic.AtomicLong

data class RateLimitState(
    val exceeded: Boolean,
    val currentRate: Long
)

/**
 * Very simple per-instance sliding window rate limiter.
 * The library is expected to be configured per service,
 * so one limiter instance == one service.
 */
class RateLimiter(
    private val limitPerWindow: Long,
    private val windowSeconds: Long
) {

    @Volatile
    private var windowStartEpochSecond: Long = currentSecond()

    private val counter = AtomicLong(0)

    fun onRequest(): RateLimitState {
        val now = currentSecond()

        synchronized(this) {
            if (now - windowStartEpochSecond >= windowSeconds) {
                windowStartEpochSecond = now
                counter.set(0)
            }

            val current = counter.incrementAndGet()
            val exceeded = current > limitPerWindow
            return RateLimitState(exceeded = exceeded, currentRate = current)
        }
    }

    private fun currentSecond(): Long = System.currentTimeMillis() / 1000
}
