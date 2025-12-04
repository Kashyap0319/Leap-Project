package com.observability.tracker

import com.observability.tracker.models.TrackingEvent
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean

interface TrackingEventDispatcher {
    fun start()
    fun enqueue(event: TrackingEvent)
    fun shutdown()
}

class BatchSender(private val config: TrackerConfig) : TrackingEventDispatcher {
    private val client = OkHttpClient()
    private val channel = Channel<TrackingEvent>(config.channelCapacity)
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val running = AtomicBoolean(false)
    private val json = Json { encodeDefaults = true; ignoreUnknownKeys = true }
    private val flushMutex = Mutex()

    override fun start() {
        if (running.compareAndSet(false, true)) {
            scope.launch { loop() }
        }
    }

    override fun enqueue(event: TrackingEvent) {
        scope.launch {
            channel.send(event)
        }
    }

    private suspend fun loop() {
        val buffer = ArrayList<TrackingEvent>(config.batchSize)
        var lastFlush = System.currentTimeMillis()

        while (scope.isActive) {
            try {
                val ev = withTimeoutOrNull(config.flushIntervalMs) { channel.receiveCatching().getOrNull() }
                if (ev != null) buffer.add(ev)

                val now = System.currentTimeMillis()
                if (buffer.size >= config.batchSize || (now - lastFlush) >= config.flushIntervalMs) {
                    if (buffer.isNotEmpty()) {
                        flushMutex.withLock {
                            flush(buffer.toList())
                        }
                        buffer.clear()
                    }
                    lastFlush = now
                }
            } catch (e: CancellationException) {
                break
            } catch (t: Throwable) {
                // on unexpected exceptions, attempt to persist buffer and continue
                tryPersist(buffer)
                buffer.clear()
                delay(1000)
            }
        }

        // graceful shutdown flush
        if (buffer.isNotEmpty()) flush(buffer)
    }

    private fun flush(events: List<TrackingEvent>) {
        var attempt = 0
        val bodyJson = json.encodeToString(events)
        val mediaType = "application/json; charset=utf-8".toMediaType()
        val requestBody = bodyJson.toRequestBody(mediaType)
        val req = Request.Builder().url(config.collectorUrl).post(requestBody).build()

        while (attempt < config.retryMaxAttempts) {
            try {
                client.newCall(req).execute().use { resp ->
                    if (resp.isSuccessful) return
                    else attempt++
                }
            } catch (t: Throwable) {
                attempt++
                Thread.sleep(200L * (1 shl attempt.coerceAtMost(5)))
            }
        }

        // if we reach here, all retries failed -> fallback persist
        tryPersist(events)
    }

    private fun tryPersist(events: List<TrackingEvent>) {
        try {
            val file = File(config.fallbackFile)
            file.appendText(events.joinToString(separator = System.lineSeparator()) { json.encodeToString(it) } + System.lineSeparator())
        } catch (_: Throwable) {
            // last resort: swallow - cannot do more in library
        }
    }

    override fun shutdown() {
        scope.cancel()
        running.set(false)
    }
}
