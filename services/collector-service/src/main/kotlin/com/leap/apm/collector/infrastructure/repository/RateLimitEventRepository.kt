package com.leap.apm.collector.infrastructure.repository

import com.leap.apm.collector.domain.model.RateLimitEventDocument
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.stereotype.Repository

/**
 * Separate repository keeps rate-limit stats queryable for the dashboard.
 */
@Repository
class RateLimitEventRepository(private val mongoTemplate: MongoTemplate) {
    fun save(event: RateLimitEventDocument) {
        mongoTemplate.save(event)
    }
}
