package com.huspy.template.web.requests.agent

import com.huspy.template.core.agent.dto.CreateAgentDto
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank

data class CreateAgentRequest(
    @field:NotBlank
    val name: String,
    @field:NotBlank
    @field:Email
    val email: String,
    @field:NotBlank
    val phone: String,
) {
    fun toDto() =
        CreateAgentDto(
            name = name,
            email = email,
            phone = phone,
        )
}
