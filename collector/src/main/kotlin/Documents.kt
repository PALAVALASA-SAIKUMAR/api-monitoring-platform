package com.leap.collector

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant

@Document("raw_logs")
data class ApiLogDocument(
    @Id val id: String? = null,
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

@Document("rate_limit_events")
data class RateLimitEventDocument(
    @Id val id: String? = null,
    val timestamp: Instant,
    val serviceName: String,
    val endpoint: String?,
    val limitConfigured: Long,
    val observedNote: String? = "rate-limit-hit"
)

@Document("incidents")
data class IncidentDocument(
    @Id val id: String? = null,
    val serviceName: String,
    val endpoint: String?,
    val alertType: String,     // "slow", "error", "rate-limit"
    val firstSeen: Instant,
    var lastSeen: Instant,
    var status: String = "open",   // "open" or "resolved"
    var resolutionNote: String? = null,
    var resolvedBy: String? = null,
    var resolvedAt: Instant? = null,
    var version: Long = 0L
)

@Document("alerts_history")
data class AlertRecordDocument(
    @Id val id: String? = null,
    val incidentId: String?,
    val timestamp: Instant,
    val alertType: String,
    val serviceName: String,
    val endpoint: String?,
    val extra: Map<String, Any?> = emptyMap()
)

@Document("users")
data class UserDocument(
    @Id val id: String? = null,
    val username: String,
    val password: String,
    val roles: List<String>
)
