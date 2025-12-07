package com.leap.collector

import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.context.annotation.Configuration

@Configuration
@ConfigurationPropertiesScan(basePackageClasses = [JwtProperties::class, AuthUsersProperties::class])
class PropertiesScanConfig
