package com.huspy.template.web.controllers

import com.huspy.agents.api.AgentsApi
import com.huspy.agents.model.AgentCreatedResponse
import com.huspy.agents.model.AgentResponse
import com.huspy.agents.model.AgentResponsePage
import com.huspy.agents.model.AgentSearchRequest
import com.huspy.agents.model.AgentStatus
import com.huspy.agents.model.CreateAgentRequest
import com.huspy.agents.model.PageMetadata
import com.huspy.agents.model.UpdateAgentContactInfoRequest
import com.huspy.template.core.PaginatedResult
import com.huspy.template.core.agent.Agent
import com.huspy.template.core.agent.AgentFilter
import com.huspy.template.core.agent.dto.CreateAgentDto
import com.huspy.template.core.agent.dto.UpdateAgentContactInfoDto
import com.huspy.template.core.agent.usecases.CreateAgentUseCase
import com.huspy.template.core.agent.usecases.DeactivateAgentUseCase
import com.huspy.template.core.agent.usecases.FilterAgentsUseCase
import com.huspy.template.core.agent.usecases.GetAgentUseCase
import com.huspy.template.core.agent.usecases.ReactivateAgentUseCase
import com.huspy.template.core.agent.usecases.UpdateAgentContactInfoUseCase
import java.net.URI
import java.util.UUID
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/")
class AgentController(
    private val getAgentUseCase: GetAgentUseCase,
    private val createAgentUseCase: CreateAgentUseCase,
    private val filterAgentsUseCase: FilterAgentsUseCase,
    private val deactivateAgentUseCase: DeactivateAgentUseCase,
    private val reactivateAgentUseCase: ReactivateAgentUseCase,
    private val updateAgentContactInfoUseCase: UpdateAgentContactInfoUseCase,
) : AgentsApi {
    override fun createAgent(createAgentRequest: CreateAgentRequest): ResponseEntity<AgentCreatedResponse> {
        val id = createAgentUseCase.execute(toDto(createAgentRequest)).getOrThrow()
        return ResponseEntity.created(URI("/api/agents/$id")).body(AgentCreatedResponse(id))
    }

    override fun searchAgents(
        statuses: List<AgentStatus>?,
        ids: List<UUID>?,
        page: Int?,
        size: Int?,
    ): ResponseEntity<AgentResponsePage> {
        val pageable: Pageable =
            PageRequest.of(
                page ?: 1,
                size ?: 50,
                Sort.Direction.DESC,
                "createdAt",
            )

        val request = AgentSearchRequest(ids, statuses)
        val filter = toAgentFilter(request)

        val result = filterAgentsUseCase.execute(filter, pageable)
        return ResponseEntity.ok(toAgentResponsePage(result))
    }

    override fun getAgentById(agentId: UUID): ResponseEntity<AgentResponse> {
        val agent = getAgentUseCase.execute(agentId).getOrThrow()
        return ResponseEntity.ok(toAgentResponse(agent))
    }

    override fun updateAgentContactInfo(
        agentId: UUID,
        updateAgentInfoRequest: UpdateAgentContactInfoRequest,
    ): ResponseEntity<Unit> {
        updateAgentContactInfoUseCase.execute(toDto(agentId, updateAgentInfoRequest)).getOrThrow()
        return ResponseEntity.ok().build()
    }

    override fun deactivateAgent(agentId: UUID): ResponseEntity<Unit> {
        deactivateAgentUseCase.execute(agentId).getOrThrow()
        return ResponseEntity.ok().build()
    }

    override fun activateAgent(agentId: UUID): ResponseEntity<Unit> {
        reactivateAgentUseCase.execute(agentId).getOrThrow()
        return ResponseEntity.ok().build()
    }

    companion object AgentDtoMapper {
        fun toDto(request: CreateAgentRequest) =
            CreateAgentDto(
                name = request.name,
                email = request.email,
                phone = request.phone,
            )

        fun toAgentResponse(model: Agent) =
            AgentResponse(
                id = model.id,
                name = model.name,
                email = model.email,
                phone = model.phone,
                status = AgentStatus.forValue(model.status.name),
                createdAt = model.createdAt,
                updatedAt = model.updatedAt,
            )

        fun toDto(
            id: UUID,
            request: UpdateAgentContactInfoRequest,
        ) = UpdateAgentContactInfoDto(
            agentId = id,
            email = request.email,
            phone = request.phone,
        )

        fun toAgentFilter(asr: AgentSearchRequest) =
            AgentFilter(
                agentIds = asr.agentIds?.toSet(),
                statuses =
                    asr.statuses
                        ?.map {
                            com.huspy.template.core.agent.AgentStatus
                                .valueOf(it.name)
                        }?.toSet(),
            )

        fun toAgentResponsePage(input: PaginatedResult<Agent>): AgentResponsePage {
            val trn = input.map { toAgentResponse(it) }
            val metadata =
                PageMetadata(
                    input.metadata.currentPage,
                    input.metadata.currentPageSize,
                    input.metadata.totalPages,
                    input.metadata.totalCount,
                    input.metadata.hasNext,
                    input.metadata.hasPrevious,
                )
            return AgentResponsePage(metadata, trn.data)
        }
    }
}
