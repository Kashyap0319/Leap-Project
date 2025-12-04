package com.leap.apm.collector.domain.service

import com.leap.apm.collector.domain.model.ApiLogDocument
import com.leap.apm.collector.infrastructure.repository.AlertRepository
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class AlertEngineTest {

    @Test
    fun `creates alerts for slow and error logs`() {
        val stored = mutableListOf<String>()
        val repository = mockk<AlertRepository>()
        every { repository.save(any()) } answers {
            stored += firstArg<com.leap.apm.collector.domain.model.AlertDocument>().alertType.name
            firstArg()
        }
        val engine = AlertEngine(repository)
        val logs = listOf(
            ApiLogDocument(serviceId = "svc", endpoint = "/foo", method = "GET", statusCode = 200, latencyMs = 800, traceId = "a", timestamp = 1, rateLimitHit = false, error = false),
            ApiLogDocument(serviceId = "svc", endpoint = "/bar", method = "GET", statusCode = 502, latencyMs = 50, traceId = "b", timestamp = 2, rateLimitHit = true, error = true)
        )

        val count = engine.evaluate(logs)

        assertEquals(3, count)
        assertEquals(3, stored.size)
    }
}
