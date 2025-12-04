package com.observability.tracker

import com.observability.tracker.models.TrackingEvent
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.*
import kotlinx.coroutines.runBlocking

class BatchSenderTest {
    private lateinit var server: MockWebServer

    @BeforeEach
    fun setup() {
        server = MockWebServer()
        server.start()
    }

    @AfterEach
    fun teardown() {
        server.shutdown()
    }

    @Test
    fun `flushes batch to collector`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200).setBody("ok"))
        val config = TrackerConfig(collectorUrl = server.url("/api/v1/events/batch").toString(), batchSize = 2, flushIntervalMs = 500)
        val sender = BatchSender(config)
        sender.start()

        sender.enqueue(TrackingEvent("svc","/a","GET",200,10, UUID.randomUUID().toString()))
        sender.enqueue(TrackingEvent("svc","/b","GET",200,12, UUID.randomUUID().toString()))

        // wait a bit for sender to flush
        Thread.sleep(1000)

        val req = server.takeRequest()
        assertEquals("/api/v1/events/batch", req.path)
    }
}
