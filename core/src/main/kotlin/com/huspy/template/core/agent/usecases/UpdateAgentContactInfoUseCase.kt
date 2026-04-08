package com.huspy.template.core.agent.usecases

import com.huspy.template.core.agent.dto.UpdateAgentContactInfoDto
import com.huspy.template.core.agent.gateways.AgentGateway
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class UpdateAgentContactInfoUseCase(
    private val agentDataGateway: AgentGateway,
) {
    private val logger = LoggerFactory.getLogger(UpdateAgentContactInfoUseCase::class.java)

    fun execute(dto: UpdateAgentContactInfoDto): Result<Unit> {
        val agent = agentDataGateway.findById(dto.agentId).getOrThrow()

        val updatedAgent = agent.updateContactInfo(email = dto.email, phone = dto.phone)
        agentDataGateway.save(updatedAgent).getOrThrow()
        logger.info("Updating agent contact info. agent id: {}", dto.agentId)

        return Result.success(Unit)
    }
}
