package com.huspy.template.web.config

import javax.sql.DataSource
import org.flywaydb.core.Flyway
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.test.util.TestPropertyValues
import org.springframework.context.ApplicationContextInitializer
import org.springframework.context.ConfigurableApplicationContext
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Primary
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers

@Testcontainers
object PostgresTestContainer {
    @Container
    val container =
        PostgreSQLContainer<Nothing>("postgres:15.3").apply {
            withDatabaseName("template_test")
            withUsername("test")
            withPassword("test")
            withInitScript("init-testcontainers.sql")
            withUrlParam("currentSchema", "template")
            start()
        }
}

class PostgreSQLContainerInitializer : ApplicationContextInitializer<ConfigurableApplicationContext> {
    override fun initialize(applicationContext: ConfigurableApplicationContext) {
        PostgresTestContainer.container.start()
        TestPropertyValues
            .of(
                "spring.datasource.url=${PostgresTestContainer.container.jdbcUrl}",
                "spring.datasource.username=${PostgresTestContainer.container.username}",
                "spring.datasource.password=${PostgresTestContainer.container.password}",
                "spring.jpa.hibernate.ddl-auto=none",
                "spring.flyway.schemas=template",
                "spring.flyway.enabled=true",
                "spring.flyway.baseline-on-migrate=true",
                "spring.flyway.locations=classpath:db/migration",
            ).applyTo(applicationContext.environment)
    }
}

@TestConfiguration
class TestFlywayConfiguration {
    @Bean
    @Primary
    fun flyway(dataSource: DataSource): Flyway =
        Flyway
            .configure()
            .dataSource(dataSource)
            .locations("classpath:db/migration")
            .load()
            .also { it.migrate() }
}
