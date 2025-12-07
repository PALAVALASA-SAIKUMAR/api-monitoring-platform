package com.leap.collector

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.web.bind.annotation.*
import java.time.Instant

// -------- Ingest API --------

@RestController
@RequestMapping("/api/v1")
class LogIngestController(
    private val service: LogIngestService
) {

    @PostMapping("/logs")
    @ResponseStatus(HttpStatus.ACCEPTED)
    fun ingestLog(@RequestBody request: ApiLogRequest) {
        service.ingestLog(request)
    }

    @PostMapping("/logs/bulk")
    @ResponseStatus(HttpStatus.ACCEPTED)
    fun ingestLogsBulk(@RequestBody requests: List<ApiLogRequest>) {
        requests.forEach { service.ingestLog(it) }
    }

    @PostMapping("/events/rate-limit")
    @ResponseStatus(HttpStatus.ACCEPTED)
    fun ingestRateLimitEvent(@RequestBody request: RateLimitEventRequest) {
        service.ingestRateLimitEvent(request)
    }
}

// -------- Incidents API --------

data class IncidentResponse(
    val id: String,
    val serviceName: String,
    val endpoint: String?,
    val alertType: String,
    val firstSeen: Instant,
    val lastSeen: Instant,
    val status: String,
    val resolutionNote: String?,
    val resolvedBy: String?,
    val resolvedAt: Instant?,
    val version: Long
)

data class ResolveIncidentRequest(
    val resolver: String,
    val resolutionNote: String?,
    val version: Long
)

@RestController
@RequestMapping("/api/v1/incidents")
class IncidentController(
    private val metadataRepository: MetadataRepository
) {

    @GetMapping
    fun listIncidents(
        @RequestParam(required = false) status: String?,
        @RequestParam(required = false) service: String?,
        @RequestParam(required = false) endpoint: String?
    ): List<IncidentResponse> {
        val incidents = metadataRepository.findIncidents(status, service, endpoint)
        return incidents.map {
            IncidentResponse(
                id = it.id ?: "",
                serviceName = it.serviceName,
                endpoint = it.endpoint,
                alertType = it.alertType,
                firstSeen = it.firstSeen,
                lastSeen = it.lastSeen,
                status = it.status,
                resolutionNote = it.resolutionNote,
                resolvedBy = it.resolvedBy,
                resolvedAt = it.resolvedAt,
                version = it.version
            )
        }
    }

    @PatchMapping("/{id}/resolve")
    fun resolveIncident(
        @PathVariable id: String,
        @RequestBody body: ResolveIncidentRequest
    ): ResponseEntity<Any> {
        val updated = metadataRepository.resolveIncidentOptimistic(
            id = id,
            version = body.version,
            resolver = body.resolver,
            note = body.resolutionNote
        )

        return if (updated != null) {
            ResponseEntity.ok(
                IncidentResponse(
                    id = updated.id ?: "",
                    serviceName = updated.serviceName,
                    endpoint = updated.endpoint,
                    alertType = updated.alertType,
                    firstSeen = updated.firstSeen,
                    lastSeen = updated.lastSeen,
                    status = updated.status,
                    resolutionNote = updated.resolutionNote,
                    resolvedBy = updated.resolvedBy,
                    resolvedAt = updated.resolvedAt,
                    version = updated.version
                )
            )
        } else {
            ResponseEntity.status(HttpStatus.CONFLICT)
                .body(mapOf("message" to "Incident was updated by someone else. Please refresh and retry."))
        }
    }
}

// -------- Auth API --------

data class LoginRequest(val username: String, val password: String)
data class LoginResponse(val token: String)

@RestController
@RequestMapping("/api/v1/auth")
class AuthController(
    private val jwtService: JwtService,
    private val metadataRepository: MetadataRepository,
    private val passwordEncoder: PasswordEncoder,
    private val initialUsersProperties: AuthUsersProperties
) {

    @PostMapping("/login")
    fun login(@RequestBody request: LoginRequest): ResponseEntity<Any> {
        var user = metadataRepository.findUserByUsername(request.username)

        // Seed from application.yaml on first login
        if (user == null) {
            val initialUser = initialUsersProperties.users.find { it.username == request.username }
            if (initialUser != null && initialUser.password == request.password) {
                val hashed = passwordEncoder.encode(initialUser.password)
                user = metadataRepository.saveUser(
                    UserDocument(
                        username = initialUser.username,
                        password = hashed,
                        roles = initialUser.roles
                    )
                )
            }
        }

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(mapOf("message" to "Invalid credentials"))
        }

        if (!passwordEncoder.matches(request.password, user.password)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(mapOf("message" to "Invalid credentials"))
        }

        val token = jwtService.generateToken(user.username, user.roles)
        return ResponseEntity.ok(LoginResponse(token))
    }
}
