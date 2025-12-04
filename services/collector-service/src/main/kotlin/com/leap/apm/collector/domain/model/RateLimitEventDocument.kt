package com.leap.apm.collector.domain.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.index.CompoundIndex
import org.springframework.data.mongodb.core.mapping.Document

/**
 * Rate-limit hit snapshots are persisted in the same primary cluster for fast correlation with logs.
 */
@Document("rate_limit_events")
@CompoundIndex(name = "service_window_idx", def = "{'serviceId':1, 'windowStart':1}")
data class RateLimitEventDocument(
    @Id val id: String? = null,
    val serviceId: String,
    val endpoint: String,
    val windowStart: Long,
    val windowEnd: Long,
    val hits: Int,
    val threshold: Int,
    val timestamp: Long
)
