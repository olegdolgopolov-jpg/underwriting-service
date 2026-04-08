package com.huspy.template.core.fixtures

import com.huspy.template.core.agent.Agent
import com.huspy.template.core.agent.AgentStatus
import java.time.OffsetDateTime
import java.util.UUID
import net.datafaker.Faker

object AgentFixture {
    private val faker = Faker()

    fun build(
        id: UUID = UUID.randomUUID(),
        name: String = faker.name().fullName(),
        email: String = faker.internet().emailAddress(),
        phone: String = faker.phoneNumber().phoneNumber(),
        status: AgentStatus = AgentStatus.ACTIVE,
        createdAt: OffsetDateTime = OffsetDateTime.now(),
        updatedAt: OffsetDateTime = OffsetDateTime.now(),
    ): Agent =
        Agent(
            id = id,
            name = name,
            email = email,
            phone = phone,
            status = status,
            createdAt = createdAt,
            updatedAt = updatedAt,
        )
}
