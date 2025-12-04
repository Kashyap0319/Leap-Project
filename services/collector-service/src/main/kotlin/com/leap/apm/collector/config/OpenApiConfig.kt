package com.leap.apm.collector.config

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * Documenting the ingestion APIs is critical—client teams integrate via this contract.
 */
@Configuration
class OpenApiConfig {
    @Bean
    fun openApi(): OpenAPI = OpenAPI().info(
        Info()
            .title("API Collector Service")
            .version("v1")
            .description("Ingestion + Observability Collector endpoints")
    )
}
