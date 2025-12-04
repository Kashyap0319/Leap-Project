package com.leap.apm.collector.domain.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.index.CompoundIndex
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document

/**
 * Raw API log document kept in the high-volume cluster; schema is flat to keep inserts fast.
 */
@Document("api_logs")
@CompoundIndex(name = "service_timestamp_idx", def = "{'serviceId':1, 'timestamp':-1}")
data class ApiLogDocument(
    @Id val id: String? = null,
    val serviceId: String,
    val endpoint: String,
    val method: String,
    val statusCode: Int?,
    val latencyMs: Long,
    val traceId: String,
    val timestamp: Long,
    val rateLimitHit: Boolean = false,
    @Indexed val error: Boolean = false
)
