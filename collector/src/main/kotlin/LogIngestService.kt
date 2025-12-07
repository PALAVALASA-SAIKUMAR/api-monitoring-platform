package com.leap.collector

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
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

data class RateLimitEventRequest(
    val timestamp: Instant,
    val serviceName: String,
    val endpoint: String?,
    val limitConfigured: Long,
    val note: String? = "rate-limit-hit"
)

@Service
class LogIngestService(
    private val logsRepository: LogsRepository,
    private val metadataRepository: MetadataRepository,
    @Value("\${collector.alerts.latencyThresholdMs:500}")
    private val latencyThresholdMs: Long
) {

    fun ingestLog(request: ApiLogRequest) {
        val doc = ApiLogDocument(
            timestamp = request.timestamp,
            serviceName = request.serviceName,
            endpoint = request.endpoint,
            method = request.method,
            requestSizeBytes = request.requestSizeBytes,
            responseSizeBytes = request.responseSizeBytes,
            statusCode = request.statusCode,
            latencyMs = request.latencyMs,
            traceId = request.traceId
        )
        logsRepository.saveApiLog(doc)

        val isSlow = request.latencyMs > latencyThresholdMs
        val isError = request.statusCode >= 500

        if (isSlow) {
            createOrUpdateIncidentAndAlert(
                serviceName = request.serviceName,
                endpoint = request.endpoint,
                alertType = "slow"
            )
        }
        if (isError) {
            createOrUpdateIncidentAndAlert(
                serviceName = request.serviceName,
                endpoint = request.endpoint,
                alertType = "error"
            )
        }
    }

    fun ingestRateLimitEvent(request: RateLimitEventRequest) {
        val doc = RateLimitEventDocument(
            timestamp = request.timestamp,
            serviceName = request.serviceName,
            endpoint = request.endpoint,
            limitConfigured = request.limitConfigured,
            observedNote = request.note
        )
        logsRepository.saveRateLimitEvent(doc)

        createOrUpdateIncidentAndAlert(
            serviceName = request.serviceName,
            endpoint = request.endpoint,
            alertType = "rate-limit"
        )
    }

    private fun createOrUpdateIncidentAndAlert(
        serviceName: String,
        endpoint: String?,
        alertType: String
    ) {
        val now = Instant.now()

        val existing = metadataRepository.findOpenIncident(serviceName, endpoint, alertType)
        val incident = if (existing != null) {
            existing.lastSeen = now
            existing
        } else {
            IncidentDocument(
                serviceName = serviceName,
                endpoint = endpoint,
                alertType = alertType,
                firstSeen = now,
                lastSeen = now
            )
        }

        val savedIncident = metadataRepository.saveIncident(incident)

        val alert = AlertRecordDocument(
            incidentId = savedIncident.id,
            timestamp = now,
            alertType = alertType,
            serviceName = serviceName,
            endpoint = endpoint,
            extra = emptyMap()
        )
        metadataRepository.saveAlert(alert)
    }
}
