package com.leap.tracking

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("monitoring")
data class MonitoringProperties(
    var serviceName: String = "unknown-service",
    var collectorUrl: String = "http://localhost:8080",
    var enabled: Boolean = true,
    var rateLimit: RateLimitProperties = RateLimitProperties()
)

data class RateLimitProperties(
    var limit: Long = 100,
    var windowSeconds: Long = 1
)
