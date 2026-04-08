package com.huspy.template.web.controllers.fixtures

import com.huspy.template.web.requests.agent.UpdateAgentContactInfoRequest
import net.datafaker.Faker

object UpdateAgentContactInfoRequestFixture {
    private val faker = Faker()

    fun build(
        email: String = faker.internet().emailAddress(),
        phone: String = faker.phoneNumber().phoneNumber(),
    ): UpdateAgentContactInfoRequest =
        UpdateAgentContactInfoRequest(
            email = email,
            phone = phone,
        )
}
