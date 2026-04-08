package com.huspy.template.web.config

import com.huspy.template.web.config.AbstractIntegrationTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.test.context.TestPropertySource
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@TestPropertySource(properties = ["ENABLE_API_DOCS=true"])
class OpenApiConfigTest : AbstractIntegrationTest() {
    @Nested
    internal inner class ApiDocs {
        @Test
        fun `given a running service, it should expose API docs`() {
            mockMvc
                .perform(
                    get("/v3/api-docs"),
                ).andExpect(status().isOk)
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        }

        @Test
        fun `given a running service, it should expose swagger-ui`() {
            mockMvc
                .perform(
                    get("/swagger-ui/index.html"),
                ).andExpect(status().isOk)
        }
    }
}
