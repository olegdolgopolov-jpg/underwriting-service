package com.huspy.template.web.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.web.PageableHandlerMethodArgumentResolver
import org.springframework.data.web.config.PageableHandlerMethodArgumentResolverCustomizer

@Configuration
class PaginationConfig {
    @Bean
    fun defaultPaginationConfig(
        @Value("\${web.pagination.max-page-size}") maxPageSize: Int,
    ): PageableHandlerMethodArgumentResolverCustomizer =
        PageableHandlerMethodArgumentResolverCustomizer { pageableResolver: PageableHandlerMethodArgumentResolver ->
            pageableResolver.setMaxPageSize(maxPageSize)
        }
}
