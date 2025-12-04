package com.leap.apm.collector.domain.service

import com.leap.apm.collector.config.RateLimitProperties
import com.leap.apm.collector.domain.model.ApiLogDocument
import com.leap.apm.collector.domain.model.RateLimitEventDocument
import com.leap.apm.collector.infrastructure.repository.RateLimitEventRepository
import org.springframework.stereotype.Service

/**
 * Rate-limit snapshots are derived from events so we can show them alongside logs.
 */
@Service
class RateLimitService(
    private val repository: RateLimitEventRepository,
    private val properties: RateLimitProperties
) {
    fun capture(events: List<ApiLogDocument>): Int {
        var count = 0
        events.filter { it.rateLimitHit }.forEach { log ->
            val windowStart = log.timestamp - (log.timestamp % 1000)
            val windowEnd = windowStart + 1000
            val threshold = properties.serviceOverrides[log.serviceId] ?: properties.defaultRps
            repository.save(
                RateLimitEventDocument(
                    serviceId = log.serviceId,
                    endpoint = log.endpoint,
                    windowStart = windowStart,
                    windowEnd = windowEnd,
                    hits = 1,
                    threshold = threshold,
                    timestamp = log.timestamp
                )
            )
            count++
        }
        return count
    }
}
