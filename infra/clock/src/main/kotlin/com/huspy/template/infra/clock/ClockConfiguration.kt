package com.huspy.template.infra.clock

import com.huspy.commons.clock.CommonClock
import java.time.Clock
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class ClockConfiguration {
    @Bean
    fun clock(): Clock = CommonClock.clock()
}
