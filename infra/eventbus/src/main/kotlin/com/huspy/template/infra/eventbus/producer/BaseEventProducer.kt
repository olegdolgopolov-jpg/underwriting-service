package com.huspy.template.infra.eventbus.producer

import com.huspy.eventbus.core.topic.Topic
import com.huspy.eventbus.kafka.producers.AbstractSpecificRecordBaseProducer
import com.huspy.eventbus.kafka.producers.DefaultKafkaEventBusProducerFactory
import com.huspy.template.core.DomainEvent
import org.apache.avro.specific.SpecificRecord
import org.slf4j.LoggerFactory

abstract class BaseEventProducer<D : DomainEvent, T : SpecificRecord>(
    val defaultKafkaProducerFactory: DefaultKafkaEventBusProducerFactory,
    private val topic: Topic,
    private val keyPropertyName: String,
) {
    private val logger = LoggerFactory.getLogger(BaseEventProducer::class.java)

    val producer =
        object : AbstractSpecificRecordBaseProducer<T>(
            defaultKafkaProducerFactory,
            topic,
        ) {
            override fun getMessageKey(event: T): String {
                val field = event.javaClass.getDeclaredField(keyPropertyName)
                field.isAccessible = true
                return field[event].toString().also {
                    field.isAccessible = false
                }
            }
        }

    abstract fun build(event: D): T

    open fun produce(event: D) {
        logger
            .atInfo()
            .addKeyValue("event", event)
            .addKeyValue("topic", topic)
            .addKeyValue("producer", this::class.simpleName)
            .log("Publishing event to the Event Bus")
        build(event).let {
            producer.publish(it)
        }
    }
}
