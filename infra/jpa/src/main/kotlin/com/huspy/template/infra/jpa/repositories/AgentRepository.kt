package com.huspy.template.infra.jpa.repositories

import com.huspy.template.infra.jpa.entities.AgentEntity
import java.util.Optional
import java.util.UUID
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.domain.Specification
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface AgentRepository : JpaRepository<AgentEntity, UUID> {
    fun findByEmail(email: String): Optional<AgentEntity>

    fun findAll(
        query: Specification<AgentEntity>,
        page: Pageable,
    ): Page<AgentEntity>
}
