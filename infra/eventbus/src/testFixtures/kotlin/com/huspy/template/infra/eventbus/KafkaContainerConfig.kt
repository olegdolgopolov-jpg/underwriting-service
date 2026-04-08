package com.huspy.template.infra.eventbus

import com.huspy.eventbus.core.config.EventBusConfig
import com.huspy.eventbus.spring.SpringKafkaConfig
import com.huspy.template.infra.eventbus.config.EventBusInitializer
import io.confluent.kafka.schemaregistry.client.SchemaRegistryClient
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.testcontainers.context.ImportTestcontainers
import org.springframework.context.annotation.Import
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.containers.GenericContainer
import org.testcontainers.containers.Network
import org.testcontainers.containers.wait.strategy.Wait
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.kafka.ConfluentKafkaContainer
import org.testcontainers.utility.DockerImageName

interface KafkaTestContainer {
    companion object {
        @JvmStatic
        val network: Network = Network.newNetwork()

        @Container
        val kafkaContainer: ConfluentKafkaContainer =
            ConfluentKafkaContainer("confluentinc/cp-kafka:latest")
                .withNetwork(network)
                .withEnv("KAFKA_AUTO_CREATE_TOPICS_ENABLE", "true")
                .withEnv(
                    "KAFKA_LISTENER_SECURITY_PROTOCOL_MAP",
                    "BROKER:PLAINTEXT,PLAINTEXT:SASL_PLAINTEXT,CONTROLLER:PLAINTEXT",
                ).withEnv("KAFKA_LISTENER_NAME_PLAINTEXT_SASL_ENABLED_MECHANISMS", "PLAIN")
                .withEnv(
                    "KAFKA_LISTENER_NAME_PLAINTEXT_PLAIN_SASL_JAAS_CONFIG",
                    "org.apache.kafka.common.security.plain.PlainLoginModule required " +
                        "username=\"admin\" " +
                        "password=\"admin-password\" " +
                        "user_admin=\"admin-password\";",
                ).withNetworkAliases("kafka")
                .withListener("kafka:19092")
                .also {
                    it.start()
                }

        @JvmStatic
        @Container
        val schemaRegistryContainer: GenericContainer<*> =
            GenericContainer(DockerImageName.parse("confluentinc/cp-schema-registry:latest"))
                .withNetwork(network)
                .withExposedPorts(8081)
                .withEnv("SCHEMA_REGISTRY_DEBUG", "true")
                .withEnv("SCHEMA_REGISTRY_HOST_NAME", "schema-registry")
                .withEnv("SCHEMA_REGISTRY_LISTENERS", "http://0.0.0.0:8081")
                .withEnv("SCHEMA_REGISTRY_KAFKASTORE_BOOTSTRAP_SERVERS", "PLAINTEXT://kafka:19092")
                .waitingFor(Wait.forHttp("/subjects").forStatusCode(200))
                .dependsOn(kafkaContainer)
                .also {
                    it.start()
                }

        @DynamicPropertySource
        @JvmStatic
        fun kafkaProperties(registry: DynamicPropertyRegistry) {
            registry.add("eventbus.enabled") { "true" }
            registry.add("eventbus.environment") { "LOCAL" }
            registry.add("eventbus.brokers") { "PLAINTEXT://${kafkaContainer.bootstrapServers}" }
            registry.add("eventbus.schema-registry-url") {
                "http://${schemaRegistryContainer.host}:${schemaRegistryContainer.firstMappedPort}"
            }
            registry.add("kafka.retries") { 0 }
            registry.add("kafka.linger.ms") { 0 }
            registry.add("kafka.security.protocol") { "SASL_PLAINTEXT" }
            registry.add("kafka.security.sasl.mechanism") { "PLAIN" }
            registry.add("kafka.security.sasl.username") { "admin" }
            registry.add("kafka.security.sasl.password") { "admin-password" }
            registry.add("kafka.batch.size") { 16384 }
            registry.add("kafka.polling.rate") { 100 }
            registry.add("kafka.buffer.memory") { 33554432 }
            registry.add("kafka.schema.cache.capacity") { 10 }
            registry.add("kafka.consumer.max-poll-records") { 10 }
            registry.add("kafka.listener.concurrency") { 1 }
        }
    }
}

@TestConfiguration
@ImportTestcontainers(KafkaTestContainer::class)
@Import(SpringKafkaConfig::class, EventBusInitializer::class)
class KafkaContainerConfig(
    schemaRegistryClient: SchemaRegistryClient,
    eventBusConfig: EventBusConfig,
) {
    init {
        // Register all the schemas here for the Kafka TestContainer to work as expected
        // schemaRegistryClient.register(
        //     "${eventBusConfig.environment.prefix}.${DocumentUploadedV1::class.qualifiedName}",
        //     AvroSchema(DocumentUploadedV1.getClassSchema()),
        // )
    }
}
