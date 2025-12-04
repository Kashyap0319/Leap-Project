package com.observability.tracker

data class TrackerConfig(
    val collectorUrl: String = "http://localhost:8080/api/v1/events/batch",
    val batchSize: Int = 50,
    val flushIntervalMs: Long = 2000,
    val channelCapacity: Int = 1000,
    val retryMaxAttempts: Int = 5,
    val fallbackFile: String = "tracker-fallback.jsonl"
)
