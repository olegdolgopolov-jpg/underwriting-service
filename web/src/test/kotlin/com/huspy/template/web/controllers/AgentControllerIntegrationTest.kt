package com.huspy.template.web.controllers

import com.huspy.template.core.agent.AgentStatus
import com.huspy.template.core.fixtures.AgentFixture
import com.huspy.template.web.config.AbstractIntegrationTest
import java.util.UUID
import org.assertj.core.api.Assertions.assertThat
import org.hamcrest.Matchers.containsString
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

class AgentControllerIntegrationTest : AbstractIntegrationTest() {
    @Nested
    internal inner class CreateAgent {
        @Test
        fun `given a request with invalid body, it should return bad request`() {
            // given
            val request = """{"invalid": "json"}"""

            // when
            mockMvc
                .perform(
                    post("/api/agents")
                        .content(request)
                        .contentType(MediaType.APPLICATION_JSON),
                ).andExpect(status().isBadRequest)
                .andExpect(jsonPath("$.detail").value("Failed to read request"))
        }

        @Test
        fun `given a request with invalid payload, it should return unprocessable entity`() {
            // given
            val request =
                CreateAgentRequestFixture.build(
                    name = "invalid name",
                    email = "invalid email",
                    phone = "invalid phone",
                )

            // when
            mockMvc
                .perform(
                    post("/api/agents")
                        .content(jsonMapper.writeValueAsString(request))
                        .contentType(MediaType.APPLICATION_JSON),
                ).andExpect(status().isUnprocessableContent)
                .andExpect(jsonPath("$.message").value("email -> must be a well-formed email address; "))

            assertNull(agentGateway.findByEmail(request.email).getOrNull())
        }

        @Test
        fun `given a request to create an agent with duplicated email, it should return conflict`() {
            // given
            val agent = givenAgent()
            val request = CreateAgentRequestFixture.build(email = agent.email)

            // when
            mockMvc
                .perform(
                    post("/api/agents")
                        .content(jsonMapper.writeValueAsString(request))
                        .contentType(MediaType.APPLICATION_JSON),
                ).andExpect(status().isConflict)
                .andExpect(jsonPath("$.message").value("Agent email already exists"))

            agentGateway.findByEmail(request.email).getOrThrow().apply {
                assertThat(id).isEqualTo(agent.id)
                assertThat(name).isEqualTo(agent.name)
                assertThat(email).isEqualTo(agent.email)
                assertThat(phone).isEqualTo(agent.phone)
                assertThat(status).isEqualTo(agent.status)
                assertThat(createdAt).isEqualTo(clock.instant())
                assertThat(updatedAt).isEqualTo(clock.instant())
            }
        }

        @Test
        fun `given a request with valid body, it should create the agent`() {
            // given
            val request = CreateAgentRequestFixture.build()

            // when
            mockMvc
                .perform(
                    post("/api/agents")
                        .content(jsonMapper.writeValueAsString(request))
                        .contentType(MediaType.APPLICATION_JSON),
                ).andExpect(status().isCreated)

            agentGateway.findByEmail(request.email).getOrThrow().apply {
                assertThat(name).isEqualTo(request.name)
                assertThat(email).isEqualTo(request.email)
                assertThat(phone).isEqualTo(request.phone)
                assertThat(status).isEqualTo(AgentStatus.ACTIVE)
                assertThat(createdAt).isEqualTo(clock.instant())
                assertThat(updatedAt).isEqualTo(clock.instant())
            }
        }
    }

    @Nested
    internal inner class GetAgent {
        @Test
        fun `given a request with a random agent id, it should return not found`() {
            // given
            val id = UUID.randomUUID()

            // when
            mockMvc
                .perform(get("/api/agents/$id"))
                .andExpect(status().isNotFound)
        }

        @Test
        fun `given a request with a valid agent id, it should return the agent`() {
            // given
            val agent = givenAgent()

            // when
            mockMvc
                .perform(get("/api/agents/${agent.id}"))
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.id").value(agent.id.toString()))
                .andExpect(jsonPath("$.name").value(agent.name))
                .andExpect(jsonPath("$.email").value(agent.email))
                .andExpect(jsonPath("$.phone").value(agent.phone))
        }
    }

    @Nested
    internal inner class UpdateAgentContactInfo {
        @Test
        fun `given a request with a random agent id, it should return not found`() {
            // given
            val id = UUID.randomUUID()
            val request = UpdateAgentContactInfoRequestFixture.build()

            // when
            mockMvc
                .perform(
                    post("/api/agents/$id/contact-info")
                        .content(jsonMapper.writeValueAsString(request))
                        .contentType(MediaType.APPLICATION_JSON),
                ).andExpect(status().isNotFound)

            assertNull(agentGateway.findByEmail(request.email).getOrNull())
        }

        @Test
        fun `given a request with an invalid email and invalid phone, it should return unprocessable entity`() {
            // given
            val agent = givenAgent()
            val request = UpdateAgentContactInfoRequestFixture.build(email = "invalid email", phone = "")

            // when
            mockMvc
                .perform(
                    post("/api/agents/${agent.id}/contact-info")
                        .content(jsonMapper.writeValueAsString(request))
                        .contentType(MediaType.APPLICATION_JSON),
                ).andExpect(status().isUnprocessableContent)
                .andExpectAll(
                    jsonPath("$.message").value(containsString("phone -> must not be blank")),
                    jsonPath("$.message").value(containsString("email -> must be a well-formed email address")),
                )
        }

        @Test
        fun `given a request with a valid agent, it should update the contact info`() {
            // given
            val agent = givenAgent()
            val request = UpdateAgentContactInfoRequestFixture.build()
            clock.setInstant(clock.instant().plusSeconds(10))

            // when
            mockMvc
                .perform(
                    post("/api/agents/${agent.id}/contact-info")
                        .content(jsonMapper.writeValueAsString(request))
                        .contentType(MediaType.APPLICATION_JSON),
                ).andExpect(status().isOk)

            agentGateway.findByEmail(request.email).getOrThrow().apply {
                assertThat(id).isEqualTo(agent.id)
                assertThat(name).isEqualTo(agent.name)
                assertThat(email).isEqualTo(request.email)
                assertThat(phone).isEqualTo(request.phone)
                assertThat(status).isEqualTo(agent.status)
                assertThat(createdAt).isEqualTo(agent.createdAt)
                assertThat(updatedAt).isEqualTo(clock.instant())
                assertThat(updatedAt).isEqualTo(agent.createdAt!!.plusSeconds(10))
            }
        }
    }

    @Nested
    internal inner class DeactivateAgent {
        @Test
        fun `given a request to deactivate a random agent id, it should return not found`() {
            // given
            val id = UUID.randomUUID()

            // when
            mockMvc
                .perform(post("/api/agents/$id/deactivate"))
                .andExpect(status().isNotFound)
        }

        @Test
        fun `given a request to deactivate an already deactivated agent, it should return unprocessable entity`() {
            // given
            val agent = givenAgent(AgentFixture.build(status = AgentStatus.INACTIVE))
            clock.setInstant(clock.instant().plusSeconds(10))

            // when
            mockMvc
                .perform(post("/api/agents/${agent.id}/deactivate"))
                .andExpect(status().isUnprocessableContent)
                .andExpect(jsonPath("$.message").value("Agent status is INACTIVE"))

            agentGateway.findByEmail(agent.email).getOrThrow().apply {
                assertThat(name).isEqualTo(agent.name)
                assertThat(status).isEqualTo(AgentStatus.INACTIVE)
                assertThat(createdAt).isEqualTo(agent.createdAt)
                assertThat(updatedAt).isEqualTo(agent.createdAt)
            }
        }

        @Test
        fun `given a request to deactivate a valid agent, it should return ok`() {
            // given
            val agent = givenAgent()
            clock.setInstant(clock.instant().plusSeconds(10))

            // when
            mockMvc
                .perform(post("/api/agents/${agent.id}/deactivate"))
                .andExpect(status().isOk)

            agentGateway.findByEmail(agent.email).getOrThrow().apply {
                assertThat(name).isEqualTo(agent.name)
                assertThat(status).isEqualTo(AgentStatus.INACTIVE)
                assertThat(createdAt).isEqualTo(agent.createdAt)
                assertThat(updatedAt).isEqualTo(clock.instant())
                assertThat(updatedAt).isEqualTo(agent.createdAt!!.plusSeconds(10))
            }
        }
    }

    @Nested
    internal inner class ReactivateAgent {
        @Test
        fun `given a request to reactivate a random agent id, it should return not found`() {
            // given
            val id = UUID.randomUUID()

            // when
            mockMvc
                .perform(post("/api/agents/$id/reactivate"))
                .andExpect(status().isNotFound)
        }

        @Test
        fun `given a request to reactivate an already active agent, it should return unprocessable entity`() {
            // given
            val agent = givenAgent(AgentFixture.build(status = AgentStatus.ACTIVE))
            clock.setInstant(clock.instant().plusSeconds(10))

            // when
            mockMvc
                .perform(post("/api/agents/${agent.id}/reactivate"))
                .andExpect(status().isUnprocessableContent)
                .andExpect(jsonPath("$.message").value("Agent status is ACTIVE"))

            agentGateway.findByEmail(agent.email).getOrThrow().apply {
                assertThat(name).isEqualTo(agent.name)
                assertThat(status).isEqualTo(AgentStatus.ACTIVE)
                assertThat(createdAt).isEqualTo(agent.createdAt)
                assertThat(updatedAt).isEqualTo(agent.createdAt)
            }
        }

        @Test
        fun `given a request to reactivate a valid agent, it should return ok`() {
            // given
            val agent = givenAgent(AgentFixture.build(status = AgentStatus.INACTIVE))
            clock.setInstant(clock.instant().plusSeconds(10))

            // when
            mockMvc
                .perform(post("/api/agents/${agent.id}/reactivate"))
                .andExpect(status().isOk)

            agentGateway.findByEmail(agent.email).getOrThrow().apply {
                assertThat(name).isEqualTo(agent.name)
                assertThat(status).isEqualTo(AgentStatus.ACTIVE)
                assertThat(createdAt).isEqualTo(agent.createdAt)
                assertThat(updatedAt).isEqualTo(clock.instant())
                assertThat(updatedAt).isEqualTo(agent.createdAt!!.plusSeconds(10))
            }
        }
    }

    @Nested
    internal inner class FilterAgents {
        @Test
        fun `given a request without agents, it should return an empty paginated list`() {
            mockMvc
                .perform(
                    get("/api/agents")
                        .param("page", "0")
                        .param("size", "50"),
                ).andExpect(status().isOk)
                .andExpect(jsonPath("$.data").isArray)
                .andExpect(jsonPath("$.data.length()").value(0))
                .andExpect(jsonPath("$.metadata.currentPage").value(0))
                .andExpect(jsonPath("$.metadata.currentPageSize").value(0))
                .andExpect(jsonPath("$.metadata.pageSize").value(50))
                .andExpect(jsonPath("$.metadata.totalCount").value(0))
                .andExpect(jsonPath("$.metadata.totalPages").value(0))
                .andExpect(jsonPath("$.metadata.hasNext").value(false))
                .andExpect(jsonPath("$.metadata.hasPrevious").value(false))
        }

        @Test
        fun `given a request filtering active agents, it should return paginated list of active agents`() {
            givenAgent(AgentFixture.build(status = AgentStatus.ACTIVE))
            givenAgent(AgentFixture.build(status = AgentStatus.INACTIVE))

            mockMvc
                .perform(
                    get("/api/agents")
                        .param("page", "0")
                        .param("size", "50")
                        .param("statuses", "ACTIVE"),
                ).andExpect(status().isOk)
                .andExpect(jsonPath("$.data").isArray)
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].status").value("ACTIVE"))
                .andExpect(jsonPath("$.metadata.currentPage").value(0))
                .andExpect(jsonPath("$.metadata.currentPageSize").value(1))
                .andExpect(jsonPath("$.metadata.pageSize").value(50))
                .andExpect(jsonPath("$.metadata.totalCount").value(1))
                .andExpect(jsonPath("$.metadata.totalPages").value(1))
                .andExpect(jsonPath("$.metadata.hasNext").value(false))
                .andExpect(jsonPath("$.metadata.hasPrevious").value(false))
        }

        @Test
        fun `given a request filtering multiple agents, it should return the correct pagination metadata`() {
            (1..3).map { givenAgent() }

            mockMvc
                .perform(
                    get("/api/agents")
                        .param("page", "0")
                        .param("size", "1"),
                ).andExpect(status().isOk)
                .andExpect(jsonPath("$.data").isArray)
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.metadata.currentPage").value(0))
                .andExpect(jsonPath("$.metadata.currentPageSize").value(1))
                .andExpect(jsonPath("$.metadata.pageSize").value(1))
                .andExpect(jsonPath("$.metadata.totalCount").value(3))
                .andExpect(jsonPath("$.metadata.totalPages").value(3))
                .andExpect(jsonPath("$.metadata.hasNext").value(true))
                .andExpect(jsonPath("$.metadata.hasPrevious").value(false))
        }
    }
}
