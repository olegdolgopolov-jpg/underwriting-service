package com.huspy.template.web.config

import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.test.context.TestPropertySource
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultMatchers

@TestPropertySource(properties = ["ENABLE_API_DOCS=true"])
class OpenApiConfigTest : AbstractIntegrationTest() {
    @Nested
    internal inner class ApiDocs {
        @Test
        fun `given a running service, it should expose API docs`() {
            mockMvc
                .perform(
                    MockMvcRequestBuilders.get("/v3/api-docs"),
                ).andExpect(MockMvcResultMatchers.status().isOk)
                .andExpect(MockMvcResultMatchers.content().contentType(MediaType.APPLICATION_JSON))
        }

        @Test
        fun `given a running service, it should expose swagger-ui`() {
            mockMvc
                .perform(
                    MockMvcRequestBuilders.get("/swagger-ui/index.html"),
                ).andExpect(MockMvcResultMatchers.status().isOk)
        }
    }
}
