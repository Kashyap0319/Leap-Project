package com.leap.apm.collector.config

import org.springframework.boot.context.properties.ConfigurationProperties

/**
 * Keeps rate-limit tuning externalized so product teams can override defaults per service without code changes.
 */
@ConfigurationProperties(prefix = "rate-limits")
data class RateLimitProperties(
    val defaultRps: Int = 100,
    val serviceOverrides: Map<String, Int> = emptyMap()
)
