package com.huspy.template.core.agent.usecases

import com.huspy.template.core.PaginatedResult
import com.huspy.template.core.agent.Agent
import com.huspy.template.core.agent.AgentFilter
import com.huspy.template.core.agent.gateways.AgentGateway
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service

@Service
class FilterAgentsUseCase(
    private val agentDataGateway: AgentGateway,
) {
    fun execute(
        filter: AgentFilter,
        pageable: Pageable,
    ): PaginatedResult<Agent> {
        val result = agentDataGateway.findAll(filter, pageable)
        return result
    }
}
