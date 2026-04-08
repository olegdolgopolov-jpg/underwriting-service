package com.huspy.template.core

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import com.fasterxml.jackson.module.kotlin.registerKotlinModule
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary

@Configuration
class ObjectMapperConfig {
    @Bean
    @Primary
    fun objectMapper(): ObjectMapper = instance

    companion object {
        val instance by lazy {
            ObjectMapper()
                .apply {
                    registerKotlinModule()
                    registerModule(JavaTimeModule())
                    disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                    disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                    enable(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT)
                    enable(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS)
                    disable(SerializationFeature.INDENT_OUTPUT)
                    setSerializationInclusion(JsonInclude.Include.ALWAYS)
                    enable(JsonGenerator.Feature.WRITE_BIGDECIMAL_AS_PLAIN)
                }
        }
    }
}

val objectMapper = ObjectMapperConfig.instance
