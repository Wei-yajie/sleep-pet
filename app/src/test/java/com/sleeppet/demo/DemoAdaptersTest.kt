package com.sleeppet.demo

import com.sleeppet.demo.apps.DemoForegroundAppReader
import com.sleeppet.demo.apps.DemoInstalledAppReader
import com.sleeppet.demo.audio.DemoSleepAudioPlayer
import com.sleeppet.demo.reminder.InAppPetReminderPresenter
import com.sleeppet.demo.reminder.PetReminderPresentationState
import com.sleeppet.demo.time.DemoAppClock
import com.sleeppet.domain.model.SleepSound
import com.sleeppet.domain.platform.MinimizedPetModel
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DemoAdaptersTest {
    @Test
    fun demoAdaptersAreDeterministicAndStartQuietly() = runBlocking {
        val foreground = DemoForegroundAppReader()
        assertNull(foreground.currentForegroundAppId())
        foreground.setForegroundAppId("youtube")
        assertEquals("youtube", foreground.currentForegroundAppId())

        val apps = DemoInstalledAppReader().loadSelectableApps()
        assertTrue(apps.isNotEmpty())
        assertTrue(apps.none { it.isSelected })

        val audio = DemoSleepAudioPlayer()
        audio.play(SleepSound.SILENT)
        assertNull(audio.playingSound.value)

        val presenter = InAppPetReminderPresenter()
        presenter.showMinimized(MinimizedPetModel("安静等待的小狗"))
        assertTrue(presenter.presentationState.value is PetReminderPresentationState.Minimized)

        val instant = Instant.parse("2026-07-15T15:00:00Z")
        val clock = DemoAppClock(Clock.fixed(instant, ZoneOffset.UTC))
        assertEquals(instant, clock.now())
        assertEquals(ZoneOffset.UTC, clock.zoneId())
    }

    @Test
    fun demoClockAcceleratesOneLogicalMinutePerSecond() {
        val backingClock = MutableClock(Instant.parse("2026-07-15T12:00:00Z"))
        val clock = DemoAppClock(backingClock)
        clock.beginAcceleratedSession(23 * 60)

        backingClock.current = backingClock.current.plusSeconds(1)

        assertEquals(Instant.parse("2026-07-15T23:02:00Z"), clock.now())
    }
}

private class MutableClock(
    var current: Instant,
) : Clock() {
    override fun getZone() = ZoneOffset.UTC

    override fun withZone(zone: java.time.ZoneId): Clock = Clock.fixed(current, zone)

    override fun instant(): Instant = current
}
