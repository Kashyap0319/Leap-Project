package com.observability.tracker

import com.observability.tracker.models.TrackingEvent
import okhttp3.Interceptor
import okhttp3.Response
import java.util.*

/**
 * OkHttp interceptor that collects timing, status and trace info and sends events to the BatchSender.
 * Designed to be lightweight and non-blocking: it records timing and enqueues the event asynchronously.
 */
class TrackingInterceptor(
    private val serviceId: String,
    private val sender: TrackingEventDispatcher,
    private val traceHeader: String = "X-Trace-Id"
) : Interceptor {

    init {
        sender.start()
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val req = chain.request()
        val traceId = req.header(traceHeader) ?: UUID.randomUUID().toString()
        val start = System.nanoTime()
        var status: Int? = null
        try {
            val resp = chain.proceed(req.newBuilder().header(traceHeader, traceId).build())
            status = resp.code
            return resp
        } finally {
            val elapsedMs = (System.nanoTime() - start) / 1_000_000
            // enqueue without blocking caller
            runCatching {
                sender.enqueue(
                    TrackingEvent(
                        serviceId = serviceId,
                        endpoint = req.url.encodedPath,
                        method = req.method,
                        statusCode = status,
                        latencyMs = elapsedMs,
                        traceId = traceId
                    )
                )
            }
        }
    }
}
