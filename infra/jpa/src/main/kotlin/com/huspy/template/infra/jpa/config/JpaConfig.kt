package com.huspy.template.infra.jpa.config

import java.time.Clock
import org.hibernate.generator.internal.CurrentTimestampGeneration.CLOCK_SETTING_NAME
import org.springframework.boot.hibernate.autoconfigure.HibernatePropertiesCustomizer
import org.springframework.boot.persistence.autoconfigure.EntityScan
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.jpa.repository.config.EnableJpaRepositories
import org.springframework.transaction.annotation.EnableTransactionManagement

@EnableJpaRepositories(basePackages = ["com.huspy.template.infra.jpa"])
@EntityScan(basePackages = ["com.huspy.template.infra.jpa"])
@EnableTransactionManagement
@Configuration(proxyBeanMethods = false)
class JpaConfig {
    @Bean
    fun hibernatePropertiesCustomizer(clock: Clock): HibernatePropertiesCustomizer =
        HibernatePropertiesCustomizer { hibernateProperties ->
            hibernateProperties[CLOCK_SETTING_NAME] = clock
        }
}
