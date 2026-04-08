package com.huspy.template.infra.jpa.gateways

import com.huspy.template.core.DomainException
import com.huspy.template.core.PaginatedResult
import com.huspy.template.core.agent.Agent
import com.huspy.template.core.agent.AgentFilter
import com.huspy.template.core.agent.gateways.AgentGateway
import com.huspy.template.infra.jpa.entities.AgentEntity
import com.huspy.template.infra.jpa.repositories.AgentRepository
import com.huspy.template.infra.jpa.specifications.AgentFilterSpecification
import java.util.UUID
import kotlin.jvm.optionals.getOrNull
import org.slf4j.LoggerFactory
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Component

@Component
class JpaAgentGateway(
    private val agentRepository: AgentRepository,
) : AgentGateway {
    private val logger = LoggerFactory.getLogger(JpaAgentGateway::class.java)

    override fun save(agent: Agent): Result<Agent> =
        runCatching {
            val entity = agentRepository.save(AgentEntity.fromModel(agent))
            return Result.success(entity.toModel())
        }.recoverCatching { e ->
            e.isUniqueException("email")?.let { return Result.failure(it) }

            logger.error("Could not save Agent with id: {}", agent.id, e)
            return Result.failure(DomainException.UnprocessableEntity("Could not save Agent", e))
        }

    override fun findById(id: UUID): Result<Agent> {
        val agent = agentRepository.findById(id).map { it.toModel() }.getOrNull()
        if (agent != null) return Result.success(agent)
        return Result.failure(DomainException.NotFound("Agent not found", null))
    }

    override fun findByEmail(email: String): Result<Agent> {
        val agent = agentRepository.findByEmail(email).map { it.toModel() }.getOrNull()
        if (agent != null) return Result.success(agent)
        return Result.failure(DomainException.NotFound("Agent not found", null))
    }

    override fun findAll(
        filter: AgentFilter,
        page: Pageable,
    ): PaginatedResult<Agent> {
        val page = agentRepository.findAll(AgentFilterSpecification.fromFilter(filter), page)
        return PaginatedResult.fromPage(page.map { it.toModel() })
    }

    private fun Throwable.isUniqueException(field: String): DomainException? {
        if (this is DataIntegrityViolationException &&
            this.message?.contains("violates unique constraint") == true &&
            this.message?.contains(field) == true
        ) {
            return DomainException.Conflict("Agent $field already exists", this)
        }
        return null
    }
}
