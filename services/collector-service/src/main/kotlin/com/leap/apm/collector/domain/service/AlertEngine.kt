package com.leap.apm.collector.domain.service

import com.leap.apm.collector.domain.model.AlertDocument
import com.leap.apm.collector.domain.model.AlertType
import com.leap.apm.collector.domain.model.ApiLogDocument
import com.leap.apm.collector.infrastructure.repository.AlertRepository
import org.springframework.stereotype.Service

/**
 * Alerting rules stay server-side so dashboards and clients remain dumb renderers.
 */
@Service
class AlertEngine(private val repository: AlertRepository) {
    fun evaluate(logs: List<ApiLogDocument>): Int {
        var alerts = 0
        logs.forEach { log ->
            if (log.latencyMs > 500) {
                repository.save(
                    AlertDocument(
                        serviceId = log.serviceId,
                        endpoint = log.endpoint,
                        alertType = AlertType.SLOW_API,
                        triggerValue = log.latencyMs.toDouble(),
                        threshold = 500.0,
                        metadata = mapOf("traceId" to log.traceId)
                    )
                )
                alerts++
            }
            if ((log.statusCode ?: 0) >= 500) {
                repository.save(
                    AlertDocument(
                        serviceId = log.serviceId,
                        endpoint = log.endpoint,
                        alertType = AlertType.BROKEN_API,
                        triggerValue = log.statusCode?.toDouble() ?: 0.0,
                        threshold = 500.0,
                        metadata = mapOf("traceId" to log.traceId)
                    )
                )
                alerts++
            }
            if (log.rateLimitHit) {
                repository.save(
                    AlertDocument(
                        serviceId = log.serviceId,
                        endpoint = log.endpoint,
                        alertType = AlertType.RATE_LIMIT,
                        triggerValue = 1.0,
                        threshold = 1.0,
                        metadata = mapOf("traceId" to log.traceId)
                    )
                )
                alerts++
            }
        }
        return alerts
    }
}
