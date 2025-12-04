package com.leap.apm.collector.domain.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document

/**
 * Alerts live in the metadata cluster so analysts can query them without touching hot log storage.
 */
@Document("alerts")
data class AlertDocument(
    @Id val id: String? = null,
    val serviceId: String,
    val endpoint: String,
    val alertType: AlertType,
    val triggerValue: Double,
    val threshold: Double,
    @Indexed val status: AlertStatus = AlertStatus.OPEN,
    val createdAt: Long = System.currentTimeMillis(),
    val metadata: Map<String, Any?> = emptyMap()
)

enum class AlertType { SLOW_API, BROKEN_API, RATE_LIMIT }

enum class AlertStatus { OPEN, ACKED, RESOLVED }
