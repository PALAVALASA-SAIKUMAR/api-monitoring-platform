package com.leap.tracking

import com.leap.tracking.dto.ApiLogRequest
import com.leap.tracking.dto.RateLimitEventRequest
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.web.servlet.HandlerInterceptor
import java.time.Instant

/**
 * Spring MVC interceptor that captures timing + metadata and pushes it
 * to the collector using MetricsSender. Also consults the RateLimiter
 * and emits a rate-limit-hit event when the configured limit is exceeded.
 */
class MonitoringInterceptor(
    private val metricsSender: MetricsSender,
    private val rateLimiter: RateLimiter,
    private val properties: MonitoringProperties
) : HandlerInterceptor {

    companion object {
        private const val ATTR_START_TIME = "monitoringStartTime"
    }

    override fun preHandle(
        request: HttpServletRequest,
        response: HttpServletResponse,
        handler: Any
    ): Boolean {
        // Store start time for latency calculation
        request.setAttribute(ATTR_START_TIME, System.currentTimeMillis())

        // Evaluate rate limit but DO NOT block the request
        val state = rateLimiter.onRequest()
        if (state.exceeded) {
            val event = RateLimitEventRequest(
                timestamp = Instant.now(),
                serviceName = properties.serviceName,
                endpoint = request.requestURI ?: "",
                method = request.method ?: "UNKNOWN",
                limit = properties.rateLimit.limit,
                currentRate = state.currentRate
            )
            metricsSender.sendRateLimitEvent(event)
        }

        return true
    }

    override fun afterCompletion(
        request: HttpServletRequest,
        response: HttpServletResponse,
        handler: Any,
        ex: Exception?
    ) {
        val startTime = request.getAttribute(ATTR_START_TIME) as? Long ?: return
        val latencyMs = System.currentTimeMillis() - startTime

        val logRequest = ApiLogRequest(
            timestamp = Instant.now(),
            serviceName = properties.serviceName,
            endpoint = request.requestURI ?: "",
            method = request.method ?: "UNKNOWN",
            requestSizeBytes = request.contentLengthLong.takeIf { it >= 0 },
            responseSizeBytes = null, // would require a response wrapper; optional for now
            statusCode = response.status,
            latencyMs = latencyMs,
            traceId = request.getHeader("X-Trace-Id")
        )

        metricsSender.sendLog(logRequest)
    }
}
