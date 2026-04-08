package com.huspy.template.infra.jpa.specifications

import com.huspy.template.core.agent.AgentFilter
import com.huspy.template.core.agent.AgentStatus
import com.huspy.template.infra.jpa.entities.AgentEntity
import jakarta.persistence.criteria.CriteriaBuilder
import jakarta.persistence.criteria.CriteriaQuery
import jakarta.persistence.criteria.Predicate
import jakarta.persistence.criteria.Root
import java.util.UUID
import org.springframework.data.jpa.domain.Specification

class AgentFilterSpecification(
    val agentIds: Set<UUID>?,
    val statuses: Set<AgentStatus>?,
) : Specification<AgentEntity> {
    override fun toPredicate(
        root: Root<AgentEntity>,
        query: CriteriaQuery<*>?,
        criteriaBuilder: CriteriaBuilder,
    ): Predicate? {
        val predicates = mutableListOf<Predicate>()

        agentIds?.let { predicates.handleIn(root[AgentEntity::id.name], it) }
        statuses?.let { predicates.handleIn(root[AgentEntity::status.name], it) }

        return if (predicates.isEmpty()) null else criteriaBuilder.and(*predicates.toTypedArray())
    }

    companion object {
        fun fromFilter(filter: AgentFilter): AgentFilterSpecification =
            AgentFilterSpecification(
                agentIds = filter.agentIds,
                statuses = filter.statuses,
            )
    }
}
