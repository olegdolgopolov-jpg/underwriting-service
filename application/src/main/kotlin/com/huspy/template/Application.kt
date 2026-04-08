package com.huspy.template

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication(scanBasePackages = ["com.huspy.template", "com.huspy.eventbus"])
open class Application

fun main(args: Array<String>) {
    runApplication<Application>(*args)
}
