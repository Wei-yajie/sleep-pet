package com.sleeppet.domain.chat

import com.sleeppet.domain.model.ChatPath
import com.sleeppet.domain.model.NightSession
import com.sleeppet.domain.model.NightSessionStatus
import com.sleeppet.domain.platform.AppClock
import com.sleeppet.domain.repository.NightSessionRepository
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NightSessionLifecycleTest {
    @Test
    fun sessionMovesFromInProgressThroughPathSelectionToCompleted() = runBlocking {
        val repository = FakeNightSessionRepository()
        val clock = FakeAppClock(Instant.parse("2026-07-15T15:30:00Z"))
        val lifecycle = NightSessionLifecycle(repository, clock) { "session-1" }

        val started = lifecycle.start(LocalDate.of(2026, 7, 15))
        assertEquals(NightSessionStatus.IN_PROGRESS, started.status)
        assertNull(started.chatPath)
        assertNull(started.completedAt)

        assertTrue(lifecycle.recordChatPath(started.id, ChatPath.HAPPY))
        clock.now = Instant.parse("2026-07-15T15:35:00Z")
        assertTrue(lifecycle.complete(started.id))

        val completed = repository.findById(started.id)!!
        assertEquals(ChatPath.HAPPY, completed.chatPath)
        assertEquals(NightSessionStatus.COMPLETED, completed.status)
        assertEquals(clock.now, completed.completedAt)
    }

    @Test
    fun incompleteOrMissingSessionCannotBeCompleted() = runBlocking {
        val repository = FakeNightSessionRepository()
        val lifecycle = NightSessionLifecycle(
            repository,
            FakeAppClock(Instant.parse("2026-07-15T15:30:00Z")),
        ) { "session-1" }

        assertFalse(lifecycle.complete("missing"))
        val started = lifecycle.start(LocalDate.of(2026, 7, 15))
        assertFalse(lifecycle.complete(started.id))
        assertEquals(NightSessionStatus.IN_PROGRESS, repository.findById(started.id)?.status)
    }

    @Test
    fun completedSessionIsIdempotentAndCannotChangeChatPath() = runBlocking {
        val repository = FakeNightSessionRepository()
        val lifecycle = NightSessionLifecycle(
            repository,
            FakeAppClock(Instant.parse("2026-07-15T15:30:00Z")),
        ) { "session-1" }

        val started = lifecycle.start(LocalDate.of(2026, 7, 15))
        assertTrue(lifecycle.recordChatPath(started.id, ChatPath.TIRED))
        assertTrue(lifecycle.complete(started.id))
        val firstCompletedAt = repository.findById(started.id)?.completedAt

        assertTrue(lifecycle.complete(started.id))
        assertFalse(lifecycle.recordChatPath(started.id, ChatPath.ANXIOUS))
        val stored = repository.findById(started.id)!!
        assertEquals(ChatPath.TIRED, stored.chatPath)
        assertEquals(firstCompletedAt, stored.completedAt)
    }

    @Test
    fun completionTimestampNeverMovesBeforeAcceleratedSessionStart() = runBlocking {
        val repository = FakeNightSessionRepository()
        val clock = FakeAppClock(Instant.parse("2026-07-15T23:30:00Z"))
        val lifecycle = NightSessionLifecycle(repository, clock) { "session-1" }
        val started = lifecycle.start(LocalDate.of(2026, 7, 15))
        assertTrue(lifecycle.recordChatPath(started.id, ChatPath.ANXIOUS))

        clock.now = Instant.parse("2026-07-15T15:30:00Z")
        assertTrue(lifecycle.complete(started.id))

        assertEquals(started.startedAt, repository.findById(started.id)?.completedAt)
    }
}

private class FakeNightSessionRepository : NightSessionRepository {
    private val state = MutableStateFlow<List<NightSession>>(emptyList())

    override val sessions: Flow<List<NightSession>> = state

    override suspend fun upsert(session: NightSession) {
        state.value = state.value.filterNot { it.id == session.id } + session
    }

    override suspend fun findById(id: String): NightSession? = state.value.firstOrNull { it.id == id }
}

private class FakeAppClock(var now: Instant) : AppClock {
    override fun now(): Instant = now

    override fun zoneId(): ZoneId = ZoneId.of("Asia/Shanghai")
}
