package com.huspy.template.web.requests.agent

import com.huspy.template.core.agent.dto.UpdateAgentContactInfoDto
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import java.util.UUID

data class UpdateAgentContactInfoRequest(
    @field:NotBlank
    @field:Email
    val email: String,
    @field:NotBlank
    val phone: String,
) {
    fun toDto(id: UUID) =
        UpdateAgentContactInfoDto(
            agentId = id,
            email = email,
            phone = phone,
        )
}
