package com.huspy.template.infra.eventbus.config

import com.huspy.eventbus.spring.initializeEventBus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.DisposableBean
import org.springframework.context.ApplicationContext
import org.springframework.context.ApplicationListener
import org.springframework.context.annotation.Configuration
import org.springframework.context.event.ContextRefreshedEvent
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order

@Configuration
@Order(Ordered.LOWEST_PRECEDENCE)
class EventBusInitializer(
    private val applicationContext: ApplicationContext,
) : ApplicationListener<ContextRefreshedEvent>,
    DisposableBean {
    private val coroutineScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val logger = LoggerFactory.getLogger(EventBusInitializer::class.java)

    override fun onApplicationEvent(event: ContextRefreshedEvent) {
        runCatching {
            logger.atInfo().log("Initializing Event Bus")
            applicationContext.initializeEventBus(coroutineScope = coroutineScope)
        }.onFailure { e ->
            logger.error("Failed to initialize Event Bus", e)
        }
    }

    override fun destroy() {
        logger.info("Shutting down Event Bus consumers")
        coroutineScope.cancel()
    }
}
