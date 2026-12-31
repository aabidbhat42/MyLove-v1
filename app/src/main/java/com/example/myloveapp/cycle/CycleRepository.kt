package com.example.myloveapp.cycle

import com.example.myloveapp.data.dao.CycleProfileDao
import com.example.myloveapp.data.dao.DailyCheckInDao
import com.example.myloveapp.data.dao.MoodDao
import com.example.myloveapp.data.dao.PeriodDao
import com.example.myloveapp.data.dao.SymptomDao
import com.example.myloveapp.data.dao.CustomSymptomDao
import com.example.myloveapp.data.dao.SymptomFavouriteDao
import com.example.myloveapp.data.entity.CustomSymptom
import com.example.myloveapp.data.entity.SymptomFavourite
import com.example.myloveapp.data.entity.CycleProfile
import com.example.myloveapp.data.entity.DailyCheckIn
import com.example.myloveapp.data.entity.MoodEntry
import com.example.myloveapp.data.entity.PeriodEntry
import com.example.myloveapp.data.entity.SymptomEntry
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

data class HistoryDraft(
    val start: LocalDate,
    val end: LocalDate?,
    val exact: Boolean
)

@Singleton
class CycleRepository @Inject constructor(
    private val periodDao: PeriodDao,
    private val symptomDao: SymptomDao,
    private val moodDao: MoodDao,
    private val checkInDao: DailyCheckInDao,
    private val profileDao: CycleProfileDao,
    private val customSymptomDao: CustomSymptomDao,
    private val favouriteDao: SymptomFavouriteDao
) {
    fun observePeriods(): Flow<List<PeriodEntry>> = periodDao.getAll()
    fun observeSymptoms(): Flow<List<SymptomEntry>> = symptomDao.getAll()
    fun observeMoods(): Flow<List<MoodEntry>> = moodDao.getAll()
    fun observeCheckIns(): Flow<List<DailyCheckIn>> = checkInDao.observe()
    fun observeProfile(): Flow<CycleProfile?> = profileDao.observe()
    fun observeCustomSymptoms(): Flow<List<CustomSymptom>> = customSymptomDao.observe()
    fun observeFavourites(): Flow<List<SymptomFavourite>> = favouriteDao.observe()

    suspend fun logPeriodStart(date: LocalDate = LocalDate.now(), exact: Boolean = true): PeriodAction {
        val existing = periodDao.getAllOnce()
        val decision = CycleRules.start(existing, date)
        if (decision !is PeriodAction.Started) return decision
        periodDao.insert(PeriodEntry(startDate = date, datesExact = exact))
        return decision
    }

    suspend fun logPeriodEnd(date: LocalDate = LocalDate.now()): PeriodAction {
        val open = periodDao.getOpenPeriod()
        val decision = CycleRules.end(open, date, LocalDate.now())
        if (decision !is PeriodAction.Ended || open == null) return decision
        periodDao.update(open.copy(endDate = date))
        return decision
    }

    suspend fun updatePeriod(
        id: Long,
        start: LocalDate,
        end: LocalDate?,
        flow: String?,
        notes: String?,
        exact: Boolean
    ): PeriodAction {
        val existing = periodDao.getAllOnce()
        val current = existing.firstOrNull { it.id == id } ?: return PeriodAction.Rejected("That period is no longer saved.")
        val decision = CycleRules.update(existing, id, start, end)
        if (decision !is PeriodAction.Updated) return decision
        periodDao.update(
            current.copy(
                startDate = start,
                endDate = end,
                flowIntensity = flow?.ifBlank { null },
                notes = notes?.ifBlank { null },
                datesExact = exact
            )
        )
        return decision
    }

    suspend fun deletePeriod(id: Long): PeriodAction {
        periodDao.delete(id)
        return PeriodAction.Deleted
    }

    suspend fun setFlowIntensity(intensity: String): Boolean {
        val open = periodDao.getOpenPeriod() ?: return false
        periodDao.update(open.copy(flowIntensity = intensity))
        return true
    }

    suspend fun logSymptom(
        date: LocalDate,
        symptom: String,
        severity: Int,
        notes: String? = null,
        timeLabel: String? = null,
        durationMinutes: Int? = null,
        ongoing: Boolean = false
    ) {
        val clamped = severity.coerceIn(1, 10)
        symptomDao.deleteTypeOnDate(date, symptom)
        symptomDao.insert(
            SymptomEntry(
                date = date,
                symptomType = symptom,
                severity = clamped,
                notes = notes?.takeIf { it.isNotBlank() },
                timeLabel = timeLabel?.takeIf { it.isNotBlank() },
                durationMinutes = durationMinutes,
                ongoing = ongoing
            )
        )
    }

    suspend fun deleteSymptom(id: Long) {
        symptomDao.delete(id)
    }

    suspend fun logMood(
        date: LocalDate,
        mood: String,
        intensity: Int,
        notes: String? = null
    ) {
        val clamped = intensity.coerceIn(1, 10)
        moodDao.deleteOnDate(date)
        moodDao.insert(
            MoodEntry(
                date = date,
                moods = mood,
                intensity = clamped,
                notes = notes?.takeIf { it.isNotBlank() }
            )
        )
    }

    suspend fun deleteMood(id: Long) {
        moodDao.delete(id)
    }

    suspend fun saveCheckIn(entry: DailyCheckIn) {
        checkInDao.upsert(entry)
    }

    suspend fun deleteCheckIn(date: LocalDate) {
        checkInDao.delete(date)
    }

    suspend fun addCustomSymptom(label: String, category: SymptomGroup): String {
        val cleaned = label.trim().take(40)
        val key = CycleCatalog.customKey(cleaned) ?: return "Use a short name that is not already in the library."
        val existing = customSymptomDao.find(key)
        if (existing != null) return "That custom symptom is already saved."
        customSymptomDao.upsert(CustomSymptom(key, cleaned, category.name))
        return "Custom symptom saved. It is not a diagnosis."
    }

    suspend fun deleteCustomSymptom(key: String): String {
        if (symptomDao.countType(key) > 0) {
            return "That name has saved days, so it stays. You can still remove it from a single day."
        }
        customSymptomDao.delete(key)
        favouriteDao.delete(key)
        return "Custom symptom removed."
    }

    suspend fun setFavourite(key: String, favourite: Boolean) {
        if (favourite) favouriteDao.upsert(SymptomFavourite(key)) else favouriteDao.delete(key)
    }

    suspend fun saveProfile(profile: CycleProfile) {
        profileDao.upsert(profile.copy(id = 1))
    }

    suspend fun importHistory(drafts: List<HistoryDraft>): List<String> {
        val messages = mutableListOf<String>()
        val sorted = drafts.distinctBy { it.start }.sortedBy { it.start }
        sorted.forEachIndexed { index, draft ->
            if (index < sorted.lastIndex && draft.end == null) {
                val decision = CycleRules.start(periodDao.getAllOnce(), draft.start)
                if (decision is PeriodAction.Started) {
                    periodDao.insert(
                        PeriodEntry(
                            startDate = draft.start,
                            endDate = draft.start,
                            flowIntensity = "unknown",
                            notes = "End date was not known. This row keeps the start so cycle length can be calculated. It is not used as a bleeding length.",
                            datesExact = draft.exact
                        )
                    )
                    messages += "${draft.start} was saved as a start date. The end was not known, so it is not used as a period length."
                } else if (decision is PeriodAction.Rejected) {
                    messages += "${draft.start}: ${decision.message}"
                }
                return@forEachIndexed
            }
            val started = logPeriodStart(draft.start, draft.exact)
            messages += when (started) {
                PeriodAction.Started -> "${draft.start} was saved."
                is PeriodAction.Rejected -> "${draft.start}: ${started.message}"
                else -> "${draft.start} was not saved."
            }
            if (started is PeriodAction.Started && draft.end != null) {
                val ended = logPeriodEnd(draft.end)
                if (ended is PeriodAction.Rejected) messages += "${draft.start}: ${ended.message}"
            }
        }
        return messages
    }

    suspend fun clearCycleData() {
        periodDao.deleteAll()
        symptomDao.deleteAll()
        moodDao.deleteAll()
        checkInDao.deleteAll()
        profileDao.deleteAll()
        customSymptomDao.deleteAll()
        favouriteDao.deleteAll()
    }
}
