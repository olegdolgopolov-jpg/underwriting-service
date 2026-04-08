package com.huspy.template.infra.jpa

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.context.annotation.Bean
import org.testcontainers.postgresql.PostgreSQLContainer
import org.testcontainers.utility.DockerImageName

@TestConfiguration
class PostgresSqlContainerConfig {
    @Bean
    @ServiceConnection
    fun postgresSqlContainer(): PostgreSQLContainer = PostgreSQLContainer(DockerImageName.parse("postgres:18-alpine"))
           /* .withCopyFileToContainer(
                MountableFile.forClasspathResource(
                    "init-db.sql",
                ),
                "/docker-entrypoint-initdb.d/",
            )*/
}
