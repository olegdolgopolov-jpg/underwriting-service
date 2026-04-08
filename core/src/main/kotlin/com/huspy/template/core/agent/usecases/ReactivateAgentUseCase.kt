package com.huspy.template.core.agent.usecases

import com.huspy.template.core.agent.gateways.AgentGateway
import java.time.Clock
import java.time.OffsetDateTime
import java.util.UUID
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class ReactivateAgentUseCase(
    private val clock: Clock,
    private val agentDataGateway: AgentGateway,
) {
    private val logger = LoggerFactory.getLogger(ReactivateAgentUseCase::class.java)

    fun execute(id: UUID): Result<Unit> {
        val agent = agentDataGateway.findById(id).getOrThrow()

        val updatedAgent = agent.reactivate(OffsetDateTime.now(clock))
        agentDataGateway.save(updatedAgent).getOrThrow()
        logger.info("Agent with id: {} reactivated", id)

        return Result.success(Unit)
    }
}
