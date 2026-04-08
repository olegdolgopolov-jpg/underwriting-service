package com.huspy.template.core

import java.time.Instant
import java.util.UUID

interface DomainEvent {
    val eventId: UUID
    val eventTimestamp: Instant
}
