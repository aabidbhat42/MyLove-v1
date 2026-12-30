package com.example.myloveapp.sleep

import com.example.myloveapp.data.dao.SleepDao
import com.example.myloveapp.data.entity.SleepEntry
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

@Singleton
class SleepRepository @Inject constructor(
    private val dao: SleepDao
) {
    fun observe(): Flow<List<SleepEntry>> = dao.observe()

    suspend fun start(now: LocalDateTime = LocalDateTime.now()): Result<Long> {
        val open = dao.active()
        if (open != null) return Result.failure(IllegalStateException("A sleep session is already open."))
        val problem = SleepRules.problem(now, null, now)
        if (problem != null) return Result.failure(IllegalArgumentException(problem))
        if (SleepRules.overlaps(dao.all(), now, null, now)) {
            return Result.failure(IllegalArgumentException("This overlaps another sleep entry."))
        }
        return Result.success(dao.insert(SleepEntry(bedtime = now, wakeTime = null)))
    }

    suspend fun wake(now: LocalDateTime = LocalDateTime.now()): Result<Unit> {
        val open = dao.active() ?: return Result.failure(IllegalStateException("There is no open sleep session."))
        return save(open.copy(wakeTime = now), now)
    }

    suspend fun save(entry: SleepEntry, now: LocalDateTime = LocalDateTime.now()): Result<Unit> {
        val problem = SleepRules.problem(entry.bedtime, entry.wakeTime, now)
        if (problem != null) return Result.failure(IllegalArgumentException(problem))
        val rows = dao.all()
        if (SleepRules.overlaps(rows, entry.bedtime, entry.wakeTime, now, entry.id)) {
            return Result.failure(IllegalArgumentException("This overlaps another sleep entry."))
        }
        if (entry.id == 0L) dao.insert(entry) else dao.update(entry)
        return Result.success(Unit)
    }

    suspend fun delete(id: Long) = dao.delete(id)
}
