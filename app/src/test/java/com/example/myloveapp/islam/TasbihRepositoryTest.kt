package com.example.myloveapp.islam

import com.example.myloveapp.data.entity.TasbihDhikrEntity
import com.example.myloveapp.data.entity.TasbihSessionEntity
import java.time.ZoneId
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TasbihRepositoryTest {
    @Test
    fun presetsAreSeededOnceAndCarryNoScriptureReference() = runBlocking {
        val store = MemoryTasbihStore()
        val repository = repository(store, now = 1_000)
        repository.ensureReady()
        repository.ensureReady()
        val dhikr = repository.dhikr()
        assertEquals(TasbihPresets.all.map { it.label }, dhikr.map { it.label })
        assertEquals(6, store.dhikrRows.size)
        dhikr.forEach { item ->
            val text = listOfNotNull(item.label, item.arabic, item.meaning, item.transliteration).joinToString(" ")
            assertTrue(!text.contains("Bukhari", ignoreCase = true))
            assertTrue(!text.contains("hadith", ignoreCase = true))
            assertTrue(!text.contains("Quran", ignoreCase = true))
        }
        assertEquals("سُبْحَانَ اللَّهِ", dhikr.first { it.presetKey == "subhanallah" }.arabic)
        assertEquals("اللَّهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ", dhikr.first { it.presetKey == "salawat" }.arabic)
    }

    @Test
    fun incrementUndoResetAndReopenKeepHistoryAndDailyTotals() = runBlocking {
        val store = MemoryTasbihStore()
        val clock = ManualClock(1_700_000_000_000L)
        val repository = repository(store, clock)
        repository.ensureReady()
        val id = repository.dhikr().first { it.presetKey == "subhanallah" }.id
        repeat(33) { repository.increment(id) }
        val reached = repository.openSession(id)
        assertEquals(33, reached.count)
        assertEquals(33, reached.targetCount)
        assertTrue(reached.targetReachedAt != null)
        assertNull(reached.endedAt)
        repository.increment(id)
        assertEquals(34, repository.openSession(id).count)
        repository.undo(id)
        assertEquals(33, repository.openSession(id).count)
        val today = repository.today(id)
        assertEquals(33, today.first)
        assertEquals(33, today.second)
        repository.reset(id)
        assertEquals(0, repository.openSession(id).count)
        assertEquals(33, repository.today(id).first)
        val saved = repository.savedSessions()
        assertEquals(1, saved.count { it.endedAt != null && it.count == 33 })
        assertEquals(setOf("period_entries", "mood_entries", "companion_messages"), store.otherTables.keys)
        assertEquals(listOf(1, 1, 1), store.otherTables.values.toList())
        val reopened = TasbihRepository(store, clock)
        reopened.zone = ZoneId.of("Asia/Kolkata")
        assertEquals(0, reopened.openSession(id).count)
        assertEquals(33, reopened.savedSessions().first { it.endedAt != null }.count)
    }

    @Test
    fun customTargetAndCustomDhikrDoNotResetTheCount() = runBlocking {
        val store = MemoryTasbihStore()
        val repository = repository(store, now = 5_000)
        repository.ensureReady()
        val id = repository.dhikr().first().id
        repeat(4) { repository.increment(id) }
        val changed = repository.setTarget(id, 40)
        assertTrue(changed is TasbihEditResult.Saved)
        assertEquals(4, repository.openSession(id).count)
        assertEquals(40, repository.openSession(id).targetCount)
        val rejected = repository.setTarget(id, 0)
        assertTrue(rejected is TasbihEditResult.Invalid)
        assertEquals(40, repository.openSession(id).targetCount)
        val added = repository.addCustom("After prayer", "", "After prayer", "", 99)
        val customId = (added as TasbihEditResult.Saved).id
        assertEquals(0, repository.openSession(customId).count)
        assertEquals(99, repository.openSession(customId).targetCount)
        assertEquals(4, repository.openSession(id).count)
    }

    @Test
    fun undoUsesTheDayOfTheIncrement() = runBlocking {
        val store = MemoryTasbihStore()
        val clock = ManualClock(1_735_689_600_000L)
        val repository = repository(store, clock)
        repository.zone = ZoneId.of("UTC")
        repository.ensureReady()
        val id = repository.dhikr().first().id
        repository.increment(id)
        clock.time += 24L * 60L * 60L * 1000L
        repository.undo(id)
        assertEquals(0, repository.openSession(id).count)
        assertEquals(0, repository.today(id).first)
        assertEquals(0, store.daily.values.sum())
    }

    private fun repository(store: MemoryTasbihStore, now: Long): TasbihRepository {
        return repository(store, ManualClock(now))
    }

    private fun repository(store: MemoryTasbihStore, clock: ManualClock): TasbihRepository {
        return TasbihRepository(store, clock).also { it.zone = ZoneId.of("Asia/Kolkata") }
    }
}

private class ManualClock(var time: Long) : TasbihClock {
    override fun now(): Long = time
}

private class MemoryTasbihStore : TasbihStore {
    val dhikrRows = mutableListOf<TasbihDhikrEntity>()
    val sessionRows = mutableListOf<TasbihSessionEntity>()
    val daily = mutableMapOf<Pair<String, Long>, Int>()
    val otherTables = linkedMapOf(
        "period_entries" to 1,
        "mood_entries" to 1,
        "companion_messages" to 1
    )
    private var nextDhikr = 1L
    private var nextSession = 1L

    override suspend fun dhikr(): List<TasbihDhikrEntity> = dhikrRows.toList()

    override suspend fun insertDhikr(row: TasbihDhikrEntity): Long {
        val id = nextDhikr++
        dhikrRows += row.copy(id = id)
        return id
    }

    override suspend fun updateTarget(id: Long, target: Int) {
        val index = dhikrRows.indexOfFirst { it.id == id }
        dhikrRows[index] = dhikrRows[index].copy(targetCount = target)
    }

    override suspend fun activeSession(dhikrId: Long): TasbihSessionEntity? {
        return sessionRows.lastOrNull { it.dhikrId == dhikrId && it.endedAt == null }
    }

    override suspend fun insertSession(row: TasbihSessionEntity): Long {
        val id = if (row.id == 0L) nextSession++ else row.id
        sessionRows += row.copy(id = id)
        return id
    }

    override suspend fun updateSession(row: TasbihSessionEntity) {
        val index = sessionRows.indexOfFirst { it.id == row.id }
        sessionRows[index] = row
    }

    override suspend fun sessions(): List<TasbihSessionEntity> = sessionRows.toList()

    override suspend fun dailyTotal(day: String, dhikrId: Long): Int = daily[day to dhikrId] ?: 0

    override suspend fun setDailyTotal(day: String, dhikrId: Long, total: Int) {
        daily[day to dhikrId] = total
    }

    override suspend fun dayTotal(day: String): Int = daily.filterKeys { it.first == day }.values.sum()
}
