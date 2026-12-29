package com.example.myloveapp.data.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.example.myloveapp.data.entity.CompanionMessageEntity

@Dao
abstract class CompanionMessageDao {
    @Query("SELECT * FROM companion_messages ORDER BY id ASC")
    abstract suspend fun all(): List<CompanionMessageEntity>

    @Query("DELETE FROM companion_messages")
    abstract suspend fun deleteAll()

    @Query("DELETE FROM companion_messages WHERE id NOT IN (:ids)")
    abstract suspend fun deleteNotIn(ids: List<Long>)

    @Query(
        """
        INSERT INTO companion_messages (id, author, text, interrupted, createdAt)
        VALUES (:id, :author, :text, :interrupted, :createdAt)
        ON CONFLICT(id) DO UPDATE SET
            author = excluded.author,
            text = excluded.text,
            interrupted = excluded.interrupted
        """
    )
    abstract suspend fun upsert(id: Long, author: String, text: String, interrupted: Boolean, createdAt: Long)

    @Transaction
    open suspend fun replaceAll(rows: List<CompanionMessageEntity>) {
        if (rows.isEmpty()) {
            deleteAll()
            return
        }
        deleteNotIn(rows.map { it.id })
        rows.forEach { row ->
            upsert(row.id, row.author, row.text, row.interrupted, row.createdAt)
        }
    }
}
