package com.leap.apm.collector.api.controller

import com.leap.apm.collector.api.dto.BatchTrackingRequest
import com.leap.apm.collector.api.dto.BatchTrackingResponse
import com.leap.apm.collector.domain.service.LogIngestionService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/**
 * API endpoint purposely tiny so bulk of logic can be reused by async pipelines later.
 */
@RestController
@RequestMapping("/api/v1/events")
class EventIngestionController(private val ingestionService: LogIngestionService) {

    @PostMapping("/batch")
    fun ingest(@Valid @RequestBody request: BatchTrackingRequest): ResponseEntity<BatchTrackingResponse> {
        val result = ingestionService.ingest(request.events)
        return ResponseEntity.accepted().body(
            BatchTrackingResponse(
                accepted = result.accepted,
                rateLimitAlerts = result.rateLimitSignals
            )
        )
    }
}
