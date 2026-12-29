package com.example.myloveapp.islam

import com.example.myloveapp.data.dao.TasbihDao
import com.example.myloveapp.data.entity.TasbihDailyEntity
import com.example.myloveapp.data.entity.TasbihDhikrEntity
import com.example.myloveapp.data.entity.TasbihSessionEntity
import javax.inject.Inject

interface TasbihStore {
    suspend fun dhikr(): List<TasbihDhikrEntity>
    suspend fun insertDhikr(row: TasbihDhikrEntity): Long
    suspend fun updateTarget(id: Long, target: Int)
    suspend fun activeSession(dhikrId: Long): TasbihSessionEntity?
    suspend fun insertSession(row: TasbihSessionEntity): Long
    suspend fun updateSession(row: TasbihSessionEntity)
    suspend fun sessions(): List<TasbihSessionEntity>
    suspend fun dailyTotal(day: String, dhikrId: Long): Int
    suspend fun setDailyTotal(day: String, dhikrId: Long, total: Int)
    suspend fun dayTotal(day: String): Int
}

class RoomTasbihStore @Inject constructor(
    private val dao: TasbihDao
) : TasbihStore {
    override suspend fun dhikr(): List<TasbihDhikrEntity> = dao.dhikr()

    override suspend fun insertDhikr(row: TasbihDhikrEntity): Long = dao.insertDhikr(row)

    override suspend fun updateTarget(id: Long, target: Int) = dao.updateTarget(id, target)

    override suspend fun activeSession(dhikrId: Long): TasbihSessionEntity? = dao.activeSession(dhikrId)

    override suspend fun insertSession(row: TasbihSessionEntity): Long = dao.insertSession(row)

    override suspend fun updateSession(row: TasbihSessionEntity) = dao.updateSession(row)

    override suspend fun sessions(): List<TasbihSessionEntity> = dao.sessions()

    override suspend fun dailyTotal(day: String, dhikrId: Long): Int = dao.dailyTotal(day, dhikrId) ?: 0

    override suspend fun setDailyTotal(day: String, dhikrId: Long, total: Int) {
        if (dao.dailyTotal(day, dhikrId) == null) {
            dao.insertDaily(TasbihDailyEntity(day = day, dhikrId = dhikrId, total = total))
        } else {
            dao.updateDaily(day, dhikrId, total)
        }
    }

    override suspend fun dayTotal(day: String): Int = dao.dayTotal(day).toInt()
}
