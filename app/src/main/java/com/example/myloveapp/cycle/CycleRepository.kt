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

    suspend fun logPeriodStart(date: LocalDate = LocalDate.now()) {
        periodDao.insert(PeriodEntry(startDate = date))
    }

    suspend fun logPeriodEnd(date: LocalDate = LocalDate.now()) {
        val open = periodDao.getOpenPeriod() ?: return
        periodDao.update(open.copy(endDate = date))
    }

    suspend fun setFlowIntensity(intensity: String) {
        val open = periodDao.getOpenPeriod() ?: return
        periodDao.update(open.copy(flowIntensity = intensity))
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
