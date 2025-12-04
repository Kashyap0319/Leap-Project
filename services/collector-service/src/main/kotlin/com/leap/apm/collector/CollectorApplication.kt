package com.leap.apm.collector

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

/**
 * Entry point for the Collector microservice. We scan configuration properties once so that
 * Mongo + rate-limit settings are centralized and versioned via YAML/environment overrides.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
class CollectorApplication

fun main(args: Array<String>) {
    runApplication<CollectorApplication>(*args)
}
