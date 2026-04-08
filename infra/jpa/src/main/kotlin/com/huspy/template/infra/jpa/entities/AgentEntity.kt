package com.huspy.template.infra.jpa.entities

import com.huspy.template.core.agent.Agent
import com.huspy.template.core.agent.AgentStatus
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.Version
import java.time.Instant
import java.util.UUID
import org.hibernate.annotations.CreationTimestamp

@Entity
@Table(name = "agents")
data class AgentEntity(
    @Id
    val id: UUID,
    val name: String,
    val email: String,
    val phone: String,
    @Enumerated(EnumType.STRING)
    val status: AgentStatus,
    @CreationTimestamp
    @Column(updatable = false)
    val createdAt: Instant? = null,
    @Version
    val updatedAt: Instant? = null,
) {
    fun toModel() =
        Agent(
            id = this.id,
            name = this.name,
            email = this.email,
            phone = this.phone,
            status = this.status,
            createdAt = this.createdAt,
            updatedAt = this.updatedAt,
        )

    companion object {
        fun fromModel(model: Agent) =
            AgentEntity(
                id = model.id,
                name = model.name,
                email = model.email,
                phone = model.phone,
                status = model.status,
                createdAt = model.createdAt,
                updatedAt = model.updatedAt,
            )
    }
}
