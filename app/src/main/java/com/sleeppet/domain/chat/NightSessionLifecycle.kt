package com.sleeppet.domain.chat

import com.sleeppet.domain.model.ChatPath
import com.sleeppet.domain.model.NightSession
import com.sleeppet.domain.model.NightSessionStatus
import com.sleeppet.domain.platform.AppClock
import com.sleeppet.domain.repository.NightSessionRepository
import java.time.LocalDate
import java.util.UUID

class NightSessionLifecycle(
    private val repository: NightSessionRepository,
    private val clock: AppClock,
    private val idFactory: () -> String = { UUID.randomUUID().toString() },
) {
    suspend fun start(nightDate: LocalDate): NightSession {
        val session = NightSession(
            id = idFactory(),
            nightDate = nightDate,
            startedAt = clock.now(),
            completedAt = null,
            chatPath = null,
            status = NightSessionStatus.IN_PROGRESS,
        )
        repository.upsert(session)
        return session
    }

    suspend fun recordChatPath(sessionId: String, path: ChatPath): Boolean {
        val session = repository.findById(sessionId) ?: return false
        if (session.status != NightSessionStatus.IN_PROGRESS) return false
        repository.upsert(session.copy(chatPath = path))
        return true
    }

    suspend fun complete(sessionId: String): Boolean {
        val session = repository.findById(sessionId) ?: return false
        if (session.status == NightSessionStatus.COMPLETED) return true
        if (session.status != NightSessionStatus.IN_PROGRESS || session.chatPath == null) return false
        val now = clock.now()
        repository.upsert(
            session.copy(
                completedAt = if (now.isBefore(session.startedAt)) session.startedAt else now,
                status = NightSessionStatus.COMPLETED,
            ),
        )
        return true
    }
}
