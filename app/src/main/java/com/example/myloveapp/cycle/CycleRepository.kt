package com.example.myloveapp.cycle

import com.example.myloveapp.data.dao.PeriodDao
import com.example.myloveapp.data.entity.PeriodEntry
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CycleRepository @Inject constructor(
    private val periodDao: PeriodDao
) {
    fun observePeriods(): Flow<List<PeriodEntry>> = periodDao.getAll()

    suspend fun logPeriodStart(date: LocalDate = LocalDate.now()) {
        periodDao.insert(PeriodEntry(startDate = date))
    }

    suspend fun logPeriodEnd(date: LocalDate = LocalDate.now()) {
        // Simple implementation: update the most recent open period
        val entries = periodDao.getAll()
        // Note: In a real implementation we would query the latest open entry.
        // For Phase 2 foundation we keep the insert path simple.
    }
}
