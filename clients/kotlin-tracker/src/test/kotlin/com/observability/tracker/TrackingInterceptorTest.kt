package com.observability.tracker

import com.observability.tracker.models.TrackingEvent
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class TrackingInterceptorTest {
    private lateinit var server: MockWebServer

    @BeforeEach
    fun setUp() {
        server = MockWebServer()
        server.enqueue(MockResponse().setResponseCode(200))
        server.start()
    }

    @AfterEach
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `interceptor captures request metadata`() {
        val sink = RecordingDispatcher()
        val interceptor = TrackingInterceptor("orders-service", sink)
        val client = OkHttpClient.Builder().addInterceptor(interceptor).build()

        client.newCall(Request.Builder().url(server.url("/api/pay")) .build()).execute().close()

        val event = sink.events.single()
        assertEquals("orders-service", event.serviceId)
        assertEquals("/api/pay", event.endpoint)
        assertEquals("GET", event.method)
        assertEquals(200, event.statusCode)
        assertNotNull(event.traceId)
    }

    private class RecordingDispatcher : TrackingEventDispatcher {
        val events = mutableListOf<TrackingEvent>()
        override fun start() {}
        override fun enqueue(event: TrackingEvent) {
            events += event
        }
        override fun shutdown() {}
    }
}
