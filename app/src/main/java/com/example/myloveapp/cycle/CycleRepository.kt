package com.example.myloveapp.cycle

import com.example.myloveapp.data.dao.MoodDao
import com.example.myloveapp.data.dao.PeriodDao
import com.example.myloveapp.data.dao.SymptomDao
import com.example.myloveapp.data.entity.MoodEntry
import com.example.myloveapp.data.entity.PeriodEntry
import com.example.myloveapp.data.entity.SymptomEntry
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CycleRepository @Inject constructor(
    private val periodDao: PeriodDao,
    private val symptomDao: SymptomDao,
    private val moodDao: MoodDao
) {
    fun observePeriods(): Flow<List<PeriodEntry>> = periodDao.getAll()
    fun observeSymptoms(): Flow<List<SymptomEntry>> = symptomDao.getAll()
    fun observeMoods(): Flow<List<MoodEntry>> = moodDao.getAll()

    suspend fun logPeriodStart(date: LocalDate = LocalDate.now()): PeriodAction {
        val existing = periodDao.getAllOnce()
        val decision = CycleRules.start(existing, date)
        if (decision !is PeriodAction.Started) return decision
        periodDao.insert(PeriodEntry(startDate = date))
        return decision
    }

    suspend fun logPeriodEnd(date: LocalDate = LocalDate.now()): PeriodAction {
        val open = periodDao.getOpenPeriod()
        val decision = CycleRules.end(open, date, LocalDate.now())
        if (decision !is PeriodAction.Ended || open == null) return decision
        periodDao.update(open.copy(endDate = date))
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
        notes: String? = null
    ) {
        val clamped = severity.coerceIn(1, 5)
        symptomDao.insert(
            SymptomEntry(
                date = date,
                symptomType = symptom,
                severity = clamped,
                notes = notes?.takeIf { it.isNotBlank() }
            )
        )
    }

    suspend fun logMood(
        date: LocalDate,
        mood: String,
        intensity: Int,
        notes: String? = null
    ) {
        val clamped = intensity.coerceIn(1, 5)
        moodDao.insert(
            MoodEntry(
                date = date,
                moods = mood,
                intensity = clamped,
                notes = notes?.takeIf { it.isNotBlank() }
            )
        )
    }
}
