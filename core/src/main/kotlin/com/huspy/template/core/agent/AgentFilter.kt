package com.huspy.template.core.agent

import java.util.UUID

data class AgentFilter(
    val agentIds: Set<UUID>?,
    val statuses: Set<AgentStatus>?,
)
