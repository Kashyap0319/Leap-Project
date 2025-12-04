package com.leap.apm.collector.domain.service

import com.leap.apm.collector.api.dto.TrackingEventRequest
import com.leap.apm.collector.api.mapper.TrackingEventMapper
import com.leap.apm.collector.infrastructure.repository.ApiLogRepository
import org.springframework.stereotype.Service

/**
 * Dedicated service to keep controllers thin and to encapsulate batching semantics for future async pipelines.
 */
@Service
class LogIngestionService(
    private val apiLogRepository: ApiLogRepository,
    private val alertEngine: AlertEngine,
    private val rateLimitService: RateLimitService
) {
    fun ingest(events: List<TrackingEventRequest>): IngestionResult {
        val documents = events.map { TrackingEventMapper.toDocument(it) }
        apiLogRepository.saveBatch(documents)
        val alertCount = alertEngine.evaluate(documents)
        val rateLimitAlerts = rateLimitService.capture(documents)
        return IngestionResult(accepted = documents.size, alerts = alertCount, rateLimitSignals = rateLimitAlerts)
    }
}

data class IngestionResult(val accepted: Int, val alerts: Int, val rateLimitSignals: Int)
