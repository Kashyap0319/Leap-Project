package com.leap.apm.collector.infrastructure.repository

import com.leap.apm.collector.domain.model.ApiLogDocument
import mu.KotlinLogging
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.stereotype.Repository

/**
 * Template-based repository lets us persist batches in one roundtrip, keeping ingestion latency low.
 */
@Repository
class ApiLogRepository(private val mongoTemplate: MongoTemplate) {
    private val logger = KotlinLogging.logger {}

    fun saveBatch(logs: List<ApiLogDocument>) {
        if (logs.isEmpty()) return
        mongoTemplate.insert(logs, ApiLogDocument::class.java)
        logger.debug { "Persisted ${logs.size} api logs" }
    }
}
