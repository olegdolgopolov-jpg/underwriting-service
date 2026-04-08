package com.huspy.template

import java.util.TimeZone
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

@SpringBootApplication(scanBasePackages = ["com.huspy.template", "com.huspy.eventbus"])
@ConfigurationPropertiesScan
class Application

fun main(args: Array<String>) {
    // Set the system-wide Timezone. Ref: https://www.baeldung.com/spring-boot-set-default-timezone
    TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
    runApplication<Application>(*args)
}
