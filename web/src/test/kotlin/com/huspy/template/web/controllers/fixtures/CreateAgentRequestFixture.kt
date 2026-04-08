package com.huspy.template.web.controllers.fixtures

import com.huspy.template.web.requests.agent.CreateAgentRequest
import net.datafaker.Faker

object CreateAgentRequestFixture {
    private val faker = Faker()

    fun build(
        name: String = faker.name().name(),
        email: String = faker.internet().emailAddress(),
        phone: String = faker.phoneNumber().phoneNumber(),
    ): CreateAgentRequest =
        CreateAgentRequest(
            name = name,
            email = email,
            phone = phone,
        )
}
