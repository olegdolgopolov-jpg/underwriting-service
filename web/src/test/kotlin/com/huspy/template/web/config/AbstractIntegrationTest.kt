package com.huspy.template.web.config

import com.huspy.commons.clock.MutableFixedClock
import com.huspy.template.Application
import com.huspy.template.core.agent.Agent
import com.huspy.template.core.agent.gateways.AgentGateway
import com.huspy.template.core.fixtures.AgentFixture
import com.huspy.template.infra.jpa.PostgresSqlContainerConfig
import java.time.Clock
import org.junit.jupiter.api.BeforeEach
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import tools.jackson.databind.json.JsonMapper

@SpringBootTest(classes = [Application::class, TestConfig::class])
@Import(PostgresSqlContainerConfig::class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
abstract class AbstractIntegrationTest {
    @Autowired
    lateinit var mockMvc: MockMvc

    @Autowired
    lateinit var agentGateway: AgentGateway

    @Autowired
    lateinit var jdbcTemplate: JdbcTemplate

    @Autowired
    lateinit var clock: MutableFixedClock

    @Autowired
    lateinit var jsonMapper: JsonMapper

    @BeforeEach
    fun beforeEach() {
        val tables = listOf("agents")
        jdbcTemplate.execute("TRUNCATE TABLE ${tables.joinToString { it }} RESTART IDENTITY CASCADE")
    }

    fun givenAgent(agent: Agent = AgentFixture.build()): Agent = agentGateway.save(agent).getOrThrow()
}

@TestConfiguration
class TestConfig {
    @Bean
    fun clock(): Clock = MutableFixedClock.mutableFixedClock()
}
