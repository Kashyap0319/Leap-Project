package com.leap.apm.collector.api.mapper

import com.leap.apm.collector.api.dto.TrackingEventRequest
import com.leap.apm.collector.domain.model.ApiLogDocument

/**
 * Mapper keeps API contracts decoupled from persistence documents.
 */
object TrackingEventMapper {
    fun toDocument(request: TrackingEventRequest): ApiLogDocument = ApiLogDocument(
        serviceId = request.serviceId,
        endpoint = request.endpoint,
        method = request.method,
        statusCode = request.statusCode,
        latencyMs = request.latencyMs,
        traceId = request.traceId,
        timestamp = request.timestamp ?: System.currentTimeMillis(),
        rateLimitHit = request.rateLimitHit,
        error = request.statusCode?.let { it >= 500 } ?: false
    )
}
