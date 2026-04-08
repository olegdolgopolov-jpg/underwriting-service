package com.huspy.template.web.responses.agent

import com.huspy.template.core.agent.Agent
import com.huspy.template.core.agent.AgentStatus
import java.time.Instant
import java.util.UUID

data class AgentResponse(
    val id: UUID,
    val name: String,
    val email: String,
    val phone: String,
    val status: AgentStatus,
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null,
) {
    companion object {
        fun fromModel(model: Agent) =
            AgentResponse(
                id = model.id,
                name = model.name,
                email = model.email,
                phone = model.phone,
                status = model.status,
                createdAt = model.createdAt,
                updatedAt = model.updatedAt,
            )
    }
}
