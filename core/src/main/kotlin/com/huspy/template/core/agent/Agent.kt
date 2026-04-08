package com.huspy.template.core.agent

import com.huspy.template.core.DomainException
import com.huspy.template.core.todo.Todo
import java.time.OffsetDateTime
import java.util.UUID

data class Agent(
    val id: UUID,
    val name: String,
    val email: String,
    val phone: String,
    val status: AgentStatus,
    val todos: List<Todo> = emptyList(),
    val createdAt: OffsetDateTime,
    val updatedAt: OffsetDateTime,
    val version: Long = 0L,
) {
    fun updateContactInfo(
        email: String?,
        phone: String?,
        updatedAt: OffsetDateTime,
    ): Agent =
        copy(
            email = email ?: this.email,
            phone = phone ?: this.phone,
            updatedAt = updatedAt,
        )

    fun deactivate(updatedAt: OffsetDateTime): Agent {
        checkStatusIsNot(AgentStatus.INACTIVE)
        return copy(status = AgentStatus.INACTIVE, updatedAt = updatedAt)
    }

    fun reactivate(updatedAt: OffsetDateTime): Agent {
        checkStatusIsNot(AgentStatus.ACTIVE)
        return copy(status = AgentStatus.ACTIVE, updatedAt = updatedAt)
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
            createdAt: OffsetDateTime,
        ): Agent =
            Agent(
                id = UUID.randomUUID(),
                name = name,
                email = email,
                phone = phone,
                status = AgentStatus.ACTIVE,
                createdAt = createdAt,
                updatedAt = createdAt,
            )
    }
}

enum class AgentStatus {
    ACTIVE,
    INACTIVE,
}
