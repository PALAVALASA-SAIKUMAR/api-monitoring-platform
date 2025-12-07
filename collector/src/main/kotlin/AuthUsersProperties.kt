package com.leap.collector

import org.springframework.boot.context.properties.ConfigurationProperties

data class AuthUser(
    val username: String,
    val password: String,
    val roles: List<String>
)

@ConfigurationProperties(prefix = "auth")
data class AuthUsersProperties(
    val users: List<AuthUser> = emptyList()
)
