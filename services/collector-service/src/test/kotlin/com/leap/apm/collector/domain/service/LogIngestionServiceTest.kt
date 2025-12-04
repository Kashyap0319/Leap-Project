package com.leap.apm.collector.domain.service

import com.leap.apm.collector.api.dto.TrackingEventRequest
import com.leap.apm.collector.domain.model.AlertDocument
import com.leap.apm.collector.domain.model.AlertType
import com.leap.apm.collector.domain.model.ApiLogDocument
import com.leap.apm.collector.domain.model.RateLimitEventDocument
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.query.Query
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.containers.MongoDBContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers

@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
class LogIngestionServiceTest {

    companion object {
        @Container
        private val mongo = MongoDBContainer("mongo:7.0.5")

        @JvmStatic
        @DynamicPropertySource
        fun mongoProperties(registry: DynamicPropertyRegistry) {
            val uri = mongo.replicaSetUrl
            registry.add("mongo.primary.uri") { "$uri/api-observability-primary" }
            registry.add("mongo.secondary.uri") { "$uri/api-observability-meta" }
        }
    }

    @Autowired
    private lateinit var logIngestionService: LogIngestionService

    @Autowired
    private lateinit var mongoTemplate: MongoTemplate

    @Autowired
    @Qualifier("secondaryTemplate")
    private lateinit var secondaryTemplate: MongoTemplate

    @Test
    fun `persists logs triggers alerts and rate limit signals`() {
        val events = listOf(
            TrackingEventRequest(
                serviceId = "kyc",
                endpoint = "/api/kyc",
                method = "POST",
                statusCode = 502,
                latencyMs = 850,
                traceId = "trace-1",
                timestamp = System.currentTimeMillis(),
                rateLimitHit = true
            ),
            TrackingEventRequest(
                serviceId = "payments",
                endpoint = "/api/pay",
                method = "POST",
                statusCode = 200,
                latencyMs = 90,
                traceId = "trace-2",
                timestamp = System.currentTimeMillis(),
                rateLimitHit = false
            )
        )

        val result = logIngestionService.ingest(events)

        assertThat(result.accepted).isEqualTo(2)
        assertThat(result.alerts).isGreaterThanOrEqualTo(2)
        assertThat(result.rateLimitSignals).isEqualTo(1)

        val storedLogs = mongoTemplate.find(Query(), ApiLogDocument::class.java)
        assertThat(storedLogs).hasSize(2)

        val storedAlerts = secondaryTemplate.find(Query(), AlertDocument::class.java)
        assertThat(storedAlerts.any { it.alertType == AlertType.SLOW_API || it.alertType == AlertType.BROKEN_API }).isTrue()

        // ensure rate-limit events persisted on primary cluster
        val rateEvents = mongoTemplate.find(Query(), RateLimitEventDocument::class.java)
        assertThat(rateEvents).hasSize(1)
    }
}
