package com.sleeppet.demo.time

import com.sleeppet.domain.platform.AppClock
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

class DemoAppClock(
    private val clock: Clock = Clock.systemDefaultZone(),
) : AppClock {
    override fun now(): Instant = clock.instant()

    override fun zoneId(): ZoneId = clock.zone
}
