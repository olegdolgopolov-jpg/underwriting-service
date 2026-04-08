package com.huspy.template

import com.huspy.template.infra.jpa.PostgresSqlContainerConfig
import java.time.ZoneId
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.test.context.ActiveProfiles

/**
 * Verifies that the default JVM time zone is set to UTC
 * when the Spring Boot application context starts.
 */
@SpringBootTest(classes = [Application::class])
@Import(PostgresSqlContainerConfig::class)
@ActiveProfiles("test")
class TimezoneBeanFactoryPostProcessorTest {
    @Test
    fun `default time zone is UTC`() {
        assertThat(ZoneId.systemDefault()).isEqualTo(ZoneId.of("UTC"))
    }
}
