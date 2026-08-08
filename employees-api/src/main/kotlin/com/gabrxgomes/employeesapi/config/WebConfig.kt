package com.gabrxgomes.employeesapi.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.config.annotation.CorsRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

/**
 * CORS is opt-in per origin on purpose. The allowed origin is externalized to
 * `app.cors.allowed-origin` (see application.yml) instead of hardcoded, so each environment
 * (local dev, CI, prod) can point at its own frontend URL without a code change.
 */
@Configuration
class WebConfig(
    @Value("\${app.cors.allowed-origin}") private val allowedOrigin: String,
) : WebMvcConfigurer {

    override fun addCorsMappings(registry: CorsRegistry) {
        registry.addMapping("/api/**")
            .allowedOrigins(allowedOrigin)
            .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
            .allowedHeaders("*")
    }
}
