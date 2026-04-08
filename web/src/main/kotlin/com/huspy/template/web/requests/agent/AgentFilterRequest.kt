package com.huspy.template.web.requests.agent

import com.huspy.template.core.agent.AgentFilter
import com.huspy.template.core.agent.AgentStatus
import java.util.UUID

data class AgentFilterRequest(
    val agentIds: Set<UUID>?,
    val statuses: Set<AgentStatus>?,
) {
    fun toFilter() = AgentFilter(agentIds = agentIds, statuses = statuses)
}
