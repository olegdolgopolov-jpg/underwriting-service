package com.huspy.template.core.agent.gateways

import com.huspy.template.core.PaginatedResult
import com.huspy.template.core.agent.Agent
import com.huspy.template.core.agent.AgentFilter
import java.util.UUID
import org.springframework.data.domain.Pageable

interface AgentGateway {
    fun save(agent: Agent): Result<Agent>

    fun findById(id: UUID): Result<Agent>

    fun findByEmail(email: String): Result<Agent>

    fun findAll(
        filter: AgentFilter,
        page: Pageable,
    ): PaginatedResult<Agent>
}
