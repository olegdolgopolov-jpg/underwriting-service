package com.huspy.template.core.agent.usecases

import com.huspy.template.core.agent.Agent
import com.huspy.template.core.agent.dto.CreateAgentDto
import com.huspy.template.core.agent.gateways.AgentGateway
import java.util.UUID
import org.springframework.stereotype.Service

@Service
class CreateAgentUseCase(
    private val agentDataGateway: AgentGateway,
) {
    fun execute(dto: CreateAgentDto): Result<UUID> {
        val agent = Agent.newActive(dto.name, dto.email, dto.phone)
        val id = agentDataGateway.save(agent).getOrThrow().id

        return Result.success(id)
    }
}
