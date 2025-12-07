package com.leap.tracking

import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.web.client.RestTemplateBuilder
import org.springframework.context.annotation.Bean
import org.springframework.core.Ordered
import org.springframework.web.client.RestTemplate
import org.springframework.web.servlet.config.annotation.InterceptorRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

@AutoConfiguration
@EnableConfigurationProperties(MonitoringProperties::class)
class MonitoringAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    fun monitoringRestTemplate(builder: RestTemplateBuilder): RestTemplate =
        builder.build()

    @Bean
    @ConditionalOnMissingBean
    fun rateLimiter(properties: MonitoringProperties): RateLimiter =
        RateLimiter(
            limitPerWindow = properties.rateLimit.limit,
            windowSeconds = properties.rateLimit.windowSeconds
        )

    @Bean
    @ConditionalOnMissingBean
    fun metricsSender(
        restTemplate: RestTemplate,
        properties: MonitoringProperties
    ): MetricsSender = MetricsSender(restTemplate, properties)

    @Bean
    @ConditionalOnMissingBean
    fun monitoringInterceptor(
        metricsSender: MetricsSender,
        rateLimiter: RateLimiter,
        properties: MonitoringProperties
    ): MonitoringInterceptor =
        MonitoringInterceptor(metricsSender, rateLimiter, properties)

    @Bean
    fun monitoringWebMvcConfigurer(
        interceptor: MonitoringInterceptor
    ): WebMvcConfigurer = object : WebMvcConfigurer {
        override fun addInterceptors(registry: InterceptorRegistry) {
            registry.addInterceptor(interceptor)
                .order(Ordered.HIGHEST_PRECEDENCE + 10)
        }
    }
}
