package com.huspy.template.infra.jpa.config

import org.springframework.boot.autoconfigure.domain.EntityScan
import org.springframework.context.annotation.Configuration
import org.springframework.data.jpa.repository.config.EnableJpaRepositories
import org.springframework.transaction.annotation.EnableTransactionManagement

@EnableJpaRepositories(basePackages = ["com.huspy.template.infra.jpa"])
@EntityScan(basePackages = ["com.huspy.template.infra.jpa"])
@EnableTransactionManagement
@Configuration(proxyBeanMethods = false)
class JpaConfig
