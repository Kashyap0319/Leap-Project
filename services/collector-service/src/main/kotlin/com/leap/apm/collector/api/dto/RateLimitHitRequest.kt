package com.leap.apm.collector.api.dto

import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank

data class RateLimitHitRequest(
    @field:NotBlank val serviceId: String,
    @field:NotBlank val endpoint: String,
    @field:Min(0) val timestamp: Long,
    @field:Min(0) val hits: Int
)
