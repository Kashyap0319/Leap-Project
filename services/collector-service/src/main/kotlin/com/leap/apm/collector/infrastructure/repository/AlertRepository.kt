package com.leap.apm.collector.infrastructure.repository

import com.leap.apm.collector.domain.model.AlertDocument
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.stereotype.Repository

/**
 * Alerts live on the metadata cluster via the secondary template.
 */
@Repository
open class AlertRepository(@Qualifier("secondaryTemplate") private val mongoTemplate: MongoTemplate) {
    fun save(alert: AlertDocument): AlertDocument = mongoTemplate.save(alert)
}
