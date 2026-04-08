package com.huspy.template.infra.jpa.entities

import com.huspy.template.core.agent.Agent
import com.huspy.template.core.agent.AgentStatus
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.TemporalType
import jakarta.persistence.Version
import java.time.OffsetDateTime
import java.util.UUID
import org.springframework.data.jpa.repository.Temporal

@Entity
@Table(name = "agents")
class AgentEntity(
    @Id
    val id: UUID,
    val name: String,
    val email: String,
    val phone: String,
    @Enumerated(EnumType.STRING)
    val status: AgentStatus,
    @Temporal(TemporalType.TIMESTAMP)
    val createdAt: OffsetDateTime,
    @Temporal(TemporalType.TIMESTAMP)
    val updatedAt: OffsetDateTime,
    @Version
    val version: Long,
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

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as AgentEntity

        return id == other.id
    }

    override fun hashCode(): Int = id.hashCode()

    override fun toString(): String =
        "AgentEntity(id=$id, name='$name', email='$email', phone='$phone', status=$status, createdAt=$createdAt, updatedAt=$updatedAt)"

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
                version = model.version,
            )
    }
}
