package com.huspy.template.config

import io.micrometer.core.instrument.MeterRegistry
import io.micrometer.core.instrument.Tag
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.micrometer.metrics.autoconfigure.MeterRegistryCustomizer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class MetricsConfig {
    @Bean
    fun metricsCommonTags(
        @Value("\${ENVIRONMENT:local}") environment: String,
        @Value("\${APPLICATION_NAME:template-service}") appName: String,
    ): MeterRegistryCustomizer<MeterRegistry> =
        MeterRegistryCustomizer { registry: MeterRegistry ->
            registry.config().commonTags(
                listOf(
                    Tag.of("env", environment),
                    Tag.of("service", appName),
                ),
            )
        }
}
