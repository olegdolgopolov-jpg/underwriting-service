package com.huspy.template.web.controllers

import com.huspy.template.core.PaginatedResult
import com.huspy.template.core.agent.usecases.CreateAgentUseCase
import com.huspy.template.core.agent.usecases.DeactivateAgentUseCase
import com.huspy.template.core.agent.usecases.FilterAgentsUseCase
import com.huspy.template.core.agent.usecases.GetAgentUseCase
import com.huspy.template.core.agent.usecases.ReactivateAgentUseCase
import com.huspy.template.core.agent.usecases.UpdateAgentContactInfoUseCase
import com.huspy.template.web.requests.agent.AgentFilterRequest
import com.huspy.template.web.requests.agent.CreateAgentRequest
import com.huspy.template.web.requests.agent.UpdateAgentContactInfoRequest
import com.huspy.template.web.responses.agent.AgentCreatedResponse
import com.huspy.template.web.responses.agent.AgentResponse
import jakarta.validation.Valid
import java.net.URI
import java.util.UUID
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.web.PageableDefault
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/agents")
class AgentController(
    private val getAgentUseCase: GetAgentUseCase,
    private val createAgentUseCase: CreateAgentUseCase,
    private val filterAgentsUseCase: FilterAgentsUseCase,
    private val deactivateAgentUseCase: DeactivateAgentUseCase,
    private val reactivateAgentUseCase: ReactivateAgentUseCase,
    private val updateAgentContactInfoUseCase: UpdateAgentContactInfoUseCase,
) {
    @PostMapping
    fun createAgent(
        @Valid @RequestBody request: CreateAgentRequest,
    ): ResponseEntity<AgentCreatedResponse> {
        val id = createAgentUseCase.execute(request.toDto()).getOrThrow()
        return ResponseEntity.created(URI("/api/agents/$id")).body(AgentCreatedResponse(id))
    }

    @GetMapping
    fun filterAgents(
        @PageableDefault(page = 0, size = 50, sort = ["createdAt"], direction = Sort.Direction.DESC)
        pageable: Pageable,
        request: AgentFilterRequest,
    ): ResponseEntity<PaginatedResult<AgentResponse>> {
        val result = filterAgentsUseCase.execute(request.toFilter(), pageable)
        return ResponseEntity.ok(result.map { AgentResponse.fromModel(it) })
    }

    @GetMapping("{id}")
    fun getAgentById(
        @PathVariable id: UUID,
    ): ResponseEntity<AgentResponse> {
        val agent = getAgentUseCase.execute(id).getOrThrow()
        return ResponseEntity.ok(AgentResponse.fromModel(agent))
    }

    @PostMapping("{id}/contact-info")
    fun updateAgentContactInfo(
        @PathVariable id: UUID,
        @Valid @RequestBody request: UpdateAgentContactInfoRequest,
    ): ResponseEntity<Unit> {
        updateAgentContactInfoUseCase.execute(request.toDto(id)).getOrThrow()
        return ResponseEntity.ok().build()
    }

    @PostMapping("{id}/deactivate")
    fun deactivateAgentById(
        @PathVariable id: UUID,
    ): ResponseEntity<Unit> {
        deactivateAgentUseCase.execute(id).getOrThrow()
        return ResponseEntity.ok().build()
    }

    @PostMapping("{id}/reactivate")
    fun reactivateAgentById(
        @PathVariable id: UUID,
    ): ResponseEntity<Unit> {
        reactivateAgentUseCase.execute(id).getOrThrow()
        return ResponseEntity.ok().build()
    }
}
