package com.huspy.template.core.agent.usecases

import com.huspy.template.core.agent.Agent
import com.huspy.template.core.agent.gateways.AgentGateway
import java.util.UUID
import org.springframework.stereotype.Service

@Service
class GetAgentUseCase(
    private val agentDataGateway: AgentGateway,
) {
    fun execute(id: UUID): Result<Agent> = agentDataGateway.findById(id)
}
