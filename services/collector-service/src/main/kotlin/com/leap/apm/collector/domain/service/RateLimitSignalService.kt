package com.leap.apm.collector.domain.service

import com.leap.apm.collector.api.dto.RateLimitHitRequest
import com.leap.apm.collector.config.RateLimitProperties
import com.leap.apm.collector.domain.model.RateLimitEventDocument
import com.leap.apm.collector.infrastructure.repository.RateLimitEventRepository
import org.springframework.stereotype.Service

/**
 * This service is split from LogIngestionService so gateway-sourced rate-limit hits reuse the same persistence path.
 */
@Service
class RateLimitSignalService(
    private val repository: RateLimitEventRepository,
    private val properties: RateLimitProperties
) {
    fun record(request: RateLimitHitRequest) {
        val windowStart = request.timestamp - (request.timestamp % 1000)
        val windowEnd = windowStart + 1000
        val threshold = properties.serviceOverrides[request.serviceId] ?: properties.defaultRps
        repository.save(
            RateLimitEventDocument(
                serviceId = request.serviceId,
                endpoint = request.endpoint,
                windowStart = windowStart,
                windowEnd = windowEnd,
                hits = request.hits,
                threshold = threshold,
                timestamp = request.timestamp
            )
        )
    }
}
