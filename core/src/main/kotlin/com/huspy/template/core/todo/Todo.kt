package com.huspy.template.core.todo

import com.huspy.template.core.DomainException
import java.time.OffsetDateTime
import java.util.UUID

data class Todo(
    val id: UUID,
    val title: String,
    val agentId: UUID,
    val status: TodoStatus,
    val createdAt: OffsetDateTime,
    val updatedAt: OffsetDateTime,
) {
    fun complete(updatedAt: OffsetDateTime): Todo {
        checkStatusIsNot(TodoStatus.COMPLETED)
        return copy(status = TodoStatus.COMPLETED, updatedAt = updatedAt)
    }

    private fun checkStatusIsNot(st: TodoStatus) {
        if (status == st) {
            throw DomainException.UnprocessableEntity("Todo status is $st", null)
        }
    }

    companion object {
        fun newPending(
            title: String,
            agentId: UUID,
            createdAt: OffsetDateTime,
        ): Todo =
            Todo(
                id = UUID.randomUUID(),
                title = title,
                agentId = agentId,
                status = TodoStatus.PENDING,
                createdAt = createdAt,
                updatedAt = createdAt,
            )
    }
}

enum class TodoStatus {
    PENDING,
    COMPLETED,
}
