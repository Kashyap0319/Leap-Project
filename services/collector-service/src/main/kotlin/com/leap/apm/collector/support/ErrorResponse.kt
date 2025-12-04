package com.leap.apm.collector.support

import java.time.Instant

data class ErrorResponse(
    val message: String,
    val path: String,
    val timestamp: Long = Instant.now().toEpochMilli(),
    val details: Map<String, Any?> = emptyMap()
)
