package com.example.myloveapp.islam

import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class TasbihCountResult(val session: TasbihSessionState, val changed: Boolean)

sealed class TasbihEditResult {
    data class Saved(val id: Long) : TasbihEditResult()
    data class Invalid(val message: String) : TasbihEditResult()
}

interface TasbihClock {
    fun now(): Long
}

class SystemTasbihClock @Inject constructor() : TasbihClock {
    override fun now(): Long = System.currentTimeMillis()
}

@Singleton
class TasbihRepository @Inject constructor(
    private val store: TasbihStore,
    private val clock: TasbihClock
) {
    var zone: ZoneId = ZoneId.systemDefault()
    private val lock = Mutex()

    suspend fun ensureReady() = lock.withLock {
        if (store.dhikr().isNotEmpty()) return@withLock
        val now = clock.now()
        TasbihPresets.all.forEach { preset -> store.insertDhikr(preset.toEntity(now)) }
    }

    suspend fun dhikr(): List<TasbihDhikr> = store.dhikr().map { it.toModel() }

    suspend fun openSession(dhikrId: Long): TasbihSessionState = lock.withLock {
        activeOrCreate(dhikrId).toState()
    }

    suspend fun increment(dhikrId: Long): TasbihCountResult = lock.withLock {
        val current = activeOrCreate(dhikrId).toState()
        val now = clock.now()
        val next = TasbihRules.increment(current, now)
        store.updateSession(next.toEntity())
        val day = TasbihRules.dayKey(now, zone)
        store.setDailyTotal(day, dhikrId, store.dailyTotal(day, dhikrId) + 1)
        TasbihCountResult(next, changed = true)
    }

    suspend fun undo(dhikrId: Long): TasbihCountResult = lock.withLock {
        val current = activeOrCreate(dhikrId).toState()
        val result = TasbihRules.undo(current, clock.now())
        val undoneAt = result.undoneAt ?: return@withLock TasbihCountResult(current, changed = false)
        store.updateSession(result.session.toEntity())
        val day = TasbihRules.dayKey(undoneAt, zone)
        val nextTotal = (store.dailyTotal(day, dhikrId) - 1).coerceAtLeast(0)
        store.setDailyTotal(day, dhikrId, nextTotal)
        TasbihCountResult(result.session, changed = true)
    }

    suspend fun reset(dhikrId: Long): TasbihSessionState = lock.withLock {
        val current = activeOrCreate(dhikrId).toState()
        val result = TasbihRules.reset(current, clock.now())
        val closed = result.closed
        if (closed == null) return@withLock result.opened
        store.updateSession(closed.toEntity())
        val opened = result.opened
        val id = store.insertSession(opened.toEntity())
        opened.copy(id = id)
    }

    suspend fun setTarget(dhikrId: Long, target: Int): TasbihEditResult = lock.withLock {
        if (!TasbihRules.validTarget(target)) {
            return@withLock TasbihEditResult.Invalid("Target must be from 1 to 10000.")
        }
        store.updateTarget(dhikrId, target)
        val current = activeOrCreate(dhikrId).toState()
        val next = TasbihRules.changeTarget(current, target, clock.now())
        store.updateSession(next.toEntity())
        TasbihEditResult.Saved(dhikrId)
    }

    suspend fun addCustom(
        label: String,
        arabic: String,
        transliteration: String,
        meaning: String,
        target: Int
    ): TasbihEditResult = lock.withLock {
        val cleanLabel = label.trim()
        if (cleanLabel.isEmpty()) return@withLock TasbihEditResult.Invalid("A label is required.")
        if (!TasbihRules.validTarget(target)) {
            return@withLock TasbihEditResult.Invalid("Target must be from 1 to 10000.")
        }
        val now = clock.now()
        val sort = (store.dhikr().maxOfOrNull { it.sortOrder } ?: 0) + 1
        val id = store.insertDhikr(
            com.example.myloveapp.data.entity.TasbihDhikrEntity(
                label = cleanLabel,
                arabic = arabic.trim().ifEmpty { null },
                transliteration = transliteration.trim().ifEmpty { null },
                meaning = meaning.trim().ifEmpty { null },
                targetCount = target,
                presetKey = null,
                createdAt = now,
                sortOrder = sort
            )
        )
        TasbihEditResult.Saved(id)
    }

    suspend fun savedSessions(): List<TasbihSessionState> {
        return store.sessions()
            .filter { it.endedAt != null || it.targetReachedAt != null }
            .map { it.toState() }
    }

    suspend fun today(dhikrId: Long): Pair<Int, Int> {
        val day = TasbihRules.dayKey(clock.now(), zone)
        return store.dailyTotal(day, dhikrId) to store.dayTotal(day)
    }

    private suspend fun activeOrCreate(dhikrId: Long): com.example.myloveapp.data.entity.TasbihSessionEntity {
        store.activeSession(dhikrId)?.let { return it }
        val dhikr = store.dhikr().first { it.id == dhikrId }
        val now = clock.now()
        val row = com.example.myloveapp.data.entity.TasbihSessionEntity(
            dhikrId = dhikrId,
            count = 0,
            targetCount = dhikr.targetCount,
            startedAt = now,
            targetReachedAt = null,
            endedAt = null,
            updatedAt = now,
            lastIncrementAt = null
        )
        val id = store.insertSession(row)
        return row.copy(id = id)
    }
}
