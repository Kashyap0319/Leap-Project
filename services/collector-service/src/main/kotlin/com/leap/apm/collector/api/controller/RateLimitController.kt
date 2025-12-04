package com.leap.apm.collector.api.controller

import com.leap.apm.collector.api.dto.RateLimitHitRequest
import com.leap.apm.collector.domain.service.RateLimitSignalService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/**
 * Dedicated endpoint allows infra components (gateways, load balancers) to emit pure rate-limit events.
 */
@RestController
@RequestMapping("/api/v1/rate-limit")
class RateLimitController(private val signalService: RateLimitSignalService) {

    @PostMapping("/hit")
    fun recordHit(@Valid @RequestBody request: RateLimitHitRequest): ResponseEntity<Void> {
        signalService.record(request)
        return ResponseEntity.accepted().build()
    }
}
