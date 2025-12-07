package com.leap.tracking.dto

import java.time.Instant

data class RateLimitEventRequest(
    val timestamp: Instant,
    val serviceName: String,
    val endpoint: String,
    val method: String,
    val limit: Long,
    val currentRate: Long
)
