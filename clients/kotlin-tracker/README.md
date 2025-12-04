# Kotlin Tracker (clients/kotlin-tracker)

Lightweight reusable Kotlin library that provides an OkHttp interceptor and async batch sender to ship API tracking events to the Collector Service.

Usage
-----
- Add the jar to your application and wire the `TrackingInterceptor` into your OkHttp client.

Example:

```kotlin
val config = TrackerConfig(collectorUrl = "http://collector:8080/api/v1/events/batch")
val sender = BatchSender(config)
val interceptor = TrackingInterceptor(serviceId = "orders-service", sender = sender)

val client = OkHttpClient.Builder()
    .addInterceptor(interceptor)
    .build()
```

Design notes
------------
- Uses Kotlin coroutines, a bounded `Channel` and periodic flushing to achieve high-throughput non-blocking batching.
- Retries with exponential backoff and a simple disk fallback (JSON lines) for persistent failures.
- The interceptor never blocks request execution path.
