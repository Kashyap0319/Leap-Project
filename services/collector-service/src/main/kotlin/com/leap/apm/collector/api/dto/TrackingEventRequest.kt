package com.leap.apm.collector.api.dto

import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull

data class TrackingEventRequest(
    @field:NotBlank val serviceId: String,
    @field:NotBlank val endpoint: String,
    @field:NotBlank val method: String,
    val statusCode: Int?,
    @field:Min(0) val latencyMs: Long,
    @field:NotBlank val traceId: String,
    val timestamp: Long?,
    val rateLimitHit: Boolean = false
)

data class BatchTrackingRequest(
    @field:NotNull val events: List<TrackingEventRequest>
)

data class BatchTrackingResponse(
    val accepted: Int,
    val rateLimitAlerts: Int
)
