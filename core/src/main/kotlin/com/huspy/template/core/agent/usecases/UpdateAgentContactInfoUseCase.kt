package com.huspy.template.core.agent.usecases

import com.huspy.template.core.agent.dto.UpdateAgentContactInfoDto
import com.huspy.template.core.agent.gateways.AgentGateway
import java.time.Clock
import java.time.OffsetDateTime
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UpdateAgentContactInfoUseCase(
    private val clock: Clock,
    private val agentDataGateway: AgentGateway,
) {
    private val logger = LoggerFactory.getLogger(UpdateAgentContactInfoUseCase::class.java)

    @Transactional
    fun execute(dto: UpdateAgentContactInfoDto): Result<Unit> {
        val agent = agentDataGateway.findById(dto.agentId).getOrThrow()

        val updatedAgent = agent.updateContactInfo(email = dto.email, phone = dto.phone, OffsetDateTime.now(clock))
        agentDataGateway.save(updatedAgent).getOrThrow()
        logger.info("Updating agent contact info. agent id: {}", dto.agentId)

        return Result.success(Unit)
    }
}
