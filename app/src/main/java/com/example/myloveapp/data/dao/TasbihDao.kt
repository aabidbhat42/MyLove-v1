package com.example.myloveapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.myloveapp.data.entity.TasbihDailyEntity
import com.example.myloveapp.data.entity.TasbihDhikrEntity
import com.example.myloveapp.data.entity.TasbihSessionEntity

@Dao
interface TasbihDao {
    @Query("SELECT * FROM tasbih_dhikr ORDER BY sortOrder ASC, id ASC")
    suspend fun dhikr(): List<TasbihDhikrEntity>

    @Insert
    suspend fun insertDhikr(row: TasbihDhikrEntity): Long

    @Query("UPDATE tasbih_dhikr SET targetCount = :target WHERE id = :id")
    suspend fun updateTarget(id: Long, target: Int)

    @Query("SELECT * FROM tasbih_session WHERE dhikrId = :dhikrId AND endedAt IS NULL ORDER BY id DESC LIMIT 1")
    suspend fun activeSession(dhikrId: Long): TasbihSessionEntity?

    @Insert
    suspend fun insertSession(row: TasbihSessionEntity): Long

    @Update
    suspend fun updateSession(row: TasbihSessionEntity)

    @Query("SELECT * FROM tasbih_session ORDER BY id ASC")
    suspend fun sessions(): List<TasbihSessionEntity>

    @Query("SELECT total FROM tasbih_daily WHERE day = :day AND dhikrId = :dhikrId")
    suspend fun dailyTotal(day: String, dhikrId: Long): Int?

    @Insert
    suspend fun insertDaily(row: TasbihDailyEntity)

    @Query("UPDATE tasbih_daily SET total = :total WHERE day = :day AND dhikrId = :dhikrId")
    suspend fun updateDaily(day: String, dhikrId: Long, total: Int)

    @Query("SELECT COALESCE(SUM(total), 0) FROM tasbih_daily WHERE day = :day")
    suspend fun dayTotal(day: String): Long
}
