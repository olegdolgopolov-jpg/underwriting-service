package com.huspy.template.config

import java.util.TimeZone
import org.springframework.beans.factory.config.BeanFactoryPostProcessor
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory
import org.springframework.context.EnvironmentAware
import org.springframework.core.env.Environment
import org.springframework.stereotype.Component

@Component
class TimezoneBeanFactoryPostProcessor :
    BeanFactoryPostProcessor,
    EnvironmentAware {
    private lateinit var environment: Environment

    override fun setEnvironment(environment: Environment) {
        this.environment = environment
    }

    override fun postProcessBeanFactory(beanFactory: ConfigurableListableBeanFactory) {
        val applicationTimeZone = environment.getProperty("application.time-zone", "UTC")
        TimeZone.setDefault(TimeZone.getTimeZone(applicationTimeZone))
    }
}
