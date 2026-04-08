package com.huspy.template.core.agent

import com.huspy.template.core.DomainException
import com.huspy.template.core.todo.Todo
import java.time.Instant
import java.util.UUID

data class Agent(
    val id: UUID,
    val name: String,
    val email: String,
    val phone: String,
    val status: AgentStatus,
    val todos: List<Todo> = emptyList(),
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null,
) {
    fun updateContactInfo(
        email: String?,
        phone: String?,
    ): Agent =
        copy(
            email = email ?: this.email,
            phone = phone ?: this.phone,
        )

    fun deactivate(): Agent {
        checkStatusIsNot(AgentStatus.INACTIVE)
        return copy(status = AgentStatus.INACTIVE)
    }

    fun reactivate(): Agent {
        checkStatusIsNot(AgentStatus.ACTIVE)
        return copy(status = AgentStatus.ACTIVE)
    }

    private fun checkStatusIsNot(st: AgentStatus) {
        if (status == st) {
            throw DomainException.UnprocessableEntity("Agent status is $st", null)
        }
    }

    companion object {
        fun newActive(
            name: String,
            email: String,
            phone: String,
        ): Agent =
            Agent(
                id = UUID.randomUUID(),
                name = name,
                email = email,
                phone = phone,
                status = AgentStatus.ACTIVE,
            )
    }
}

enum class AgentStatus {
    ACTIVE,
    INACTIVE,
}
