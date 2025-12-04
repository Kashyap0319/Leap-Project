package com.observability.tracker.models

import kotlinx.serialization.Serializable

@Serializable
data class TrackingEvent(
    val serviceId: String,
    val endpoint: String,
    val method: String,
    val statusCode: Int?,
    val latencyMs: Long,
    val traceId: String,
    val timestamp: Long = System.currentTimeMillis(),
    val rateLimitHit: Boolean = false
)
