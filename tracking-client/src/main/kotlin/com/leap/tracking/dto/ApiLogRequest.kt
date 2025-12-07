package com.leap.tracking.dto

import java.time.Instant

data class ApiLogRequest(
    val timestamp: Instant,
    val serviceName: String,
    val endpoint: String,
    val method: String,
    val requestSizeBytes: Long? = null,
    val responseSizeBytes: Long? = null,
    val statusCode: Int,
    val latencyMs: Long,
    val traceId: String? = null
)
