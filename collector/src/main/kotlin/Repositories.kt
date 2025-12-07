package com.leap.collector

import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.data.mongodb.core.query.Query
import org.springframework.data.mongodb.core.query.Update
import org.springframework.stereotype.Repository
import java.time.Instant

@Repository
class LogsRepository(
    private val logsMongoTemplate: MongoTemplate
) {

    fun saveApiLog(doc: ApiLogDocument): ApiLogDocument =
        logsMongoTemplate.save(doc)

    fun saveRateLimitEvent(doc: RateLimitEventDocument): RateLimitEventDocument =
        logsMongoTemplate.save(doc)
}

@Repository
class MetadataRepository(
    private val metadataMongoTemplate: MongoTemplate
) {

    fun findOpenIncident(serviceName: String, endpoint: String?, alertType: String): IncidentDocument? {
        val query = Query(
            Criteria.where("serviceName").`is`(serviceName)
                .and("endpoint").`is`(endpoint)
                .and("alertType").`is`(alertType)
                .and("status").`is`("open")
        )
        return metadataMongoTemplate.findOne(query, IncidentDocument::class.java)
    }

    fun saveIncident(incident: IncidentDocument): IncidentDocument =
        metadataMongoTemplate.save(incident)

    fun saveAlert(alert: AlertRecordDocument): AlertRecordDocument =
        metadataMongoTemplate.save(alert)

    fun findIncidents(
        status: String?,
        service: String?,
        endpoint: String?
    ): List<IncidentDocument> {
        val criteria = mutableListOf<Criteria>()
        status?.let { criteria += Criteria.where("status").`is`(it) }
        service?.let { criteria += Criteria.where("serviceName").`is`(it) }
        endpoint?.let { criteria += Criteria.where("endpoint").`is`(it) }

        val query = if (criteria.isEmpty()) {
            Query()
        } else {
            Query(Criteria().andOperator(*criteria.toTypedArray()))
        }
        return metadataMongoTemplate.find(query, IncidentDocument::class.java)
    }

    /**
     * Optimistic locking: only resolves if id + version + status=open match.
     * If someone else already updated it, returns null.
     */
    fun resolveIncidentOptimistic(
        id: String,
        version: Long,
        resolver: String,
        note: String?
    ): IncidentDocument? {
        val query = Query(
            Criteria.where("_id").`is`(id)
                .and("version").`is`(version)
                .and("status").`is`("open")
        )
        val update = Update()
            .set("status", "resolved")
            .set("resolvedBy", resolver)
            .set("resolvedAt", Instant.now())
            .set("resolutionNote", note)
            .inc("version", 1)

        return metadataMongoTemplate.findAndModify(query, update, IncidentDocument::class.java)
    }

    fun findUserByUsername(username: String): UserDocument? {
        val query = Query(Criteria.where("username").`is`(username))
        return metadataMongoTemplate.findOne(query, UserDocument::class.java)
    }

    fun saveUser(user: UserDocument): UserDocument =
        metadataMongoTemplate.save(user)
}
