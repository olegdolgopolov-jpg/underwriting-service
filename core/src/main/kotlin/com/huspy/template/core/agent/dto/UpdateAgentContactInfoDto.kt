package com.huspy.template.core.agent.dto

import java.util.UUID

data class UpdateAgentContactInfoDto(
    val agentId: UUID,
    val email: String?,
    val phone: String?,
)
