package com.leap.tracking

import com.leap.tracking.dto.ApiLogRequest
import com.leap.tracking.dto.RateLimitEventRequest
import org.slf4j.LoggerFactory
import org.springframework.web.client.RestTemplate
import org.springframework.web.client.postForObject

/**
 * Small utility responsible for sending metrics to the collector.
 * Failures are swallowed and only logged so that they never break
 * the application using this library.
 */
class MetricsSender(
    private val restTemplate: RestTemplate,
    private val properties: MonitoringProperties
) {

    private val log = LoggerFactory.getLogger(MetricsSender::class.java)

    private val baseUrl: String
        get() = properties.collectorUrl.removeSuffix("/")

    fun sendLog(logRequest: ApiLogRequest) {
        if (!properties.enabled) return

        try {
            restTemplate.postForObject<Void>(
                "$baseUrl/api/v1/logs",
                logRequest
            )
        } catch (ex: Exception) {
            log.debug("Failed to send ApiLogRequest to collector: {}", ex.message)
        }
    }

    fun sendRateLimitEvent(event: RateLimitEventRequest) {
        if (!properties.enabled) return

        try {
            restTemplate.postForObject<Void>(
                "$baseUrl/api/v1/rate-limit-events",
                event
            )
        } catch (ex: Exception) {
            log.debug("Failed to send RateLimitEventRequest to collector: {}", ex.message)
        }
    }
}
