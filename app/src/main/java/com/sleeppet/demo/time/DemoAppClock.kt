package com.sleeppet.demo.time

import com.sleeppet.domain.platform.AppClock
import java.time.Clock
import java.time.Instant
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class DemoAppClock(
    private val clock: Clock = Clock.systemDefaultZone(),
) : AppClock {
    private var sessionStartedAt: Instant? = null
    private var logicalSessionStart: Instant? = null

    override fun now(): Instant {
        val startedAt = sessionStartedAt ?: return clock.instant()
        val logicalStart = logicalSessionStart ?: return clock.instant()
        val elapsed = Duration.between(startedAt, clock.instant()).toMillis()
        return logicalStart.plusMillis(elapsed * ACCELERATION)
    }

    override fun zoneId(): ZoneId = clock.zone

    fun beginAcceleratedSession(startMinute: Int) {
        val date = clock.instant().atZone(zoneId()).toLocalDate()
        logicalSessionStart = ZonedDateTime.of(
            LocalDate.of(date.year, date.month, date.dayOfMonth),
            LocalTime.MIDNIGHT,
            zoneId(),
        ).plusMinutes(startMinute.toLong() + 1L).toInstant()
        sessionStartedAt = clock.instant()
    }

    fun resetSession() {
        sessionStartedAt = null
        logicalSessionStart = null
    }

    private companion object {
        const val ACCELERATION = 60L
    }
}
