package com.example.myloveapp.data

import java.sql.DriverManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TasbihMigrationTest {
    @Test
    fun migrationCreatesTasbihTablesAndLeavesOtherRows() {
        val connection = DriverManager.getConnection("jdbc:sqlite::memory:")
        connection.createStatement().use { statement ->
            statement.execute("CREATE TABLE period_entries (id INTEGER PRIMARY KEY NOT NULL, notes TEXT)")
            statement.execute("CREATE TABLE mood_entries (id INTEGER PRIMARY KEY NOT NULL, mood TEXT)")
            statement.execute("CREATE TABLE companion_messages (id INTEGER PRIMARY KEY NOT NULL, text TEXT)")
            statement.execute("INSERT INTO period_entries (id, notes) VALUES (1, 'keep')")
            statement.execute("INSERT INTO mood_entries (id, mood) VALUES (2, 'calm')")
            statement.execute("INSERT INTO companion_messages (id, text) VALUES (3, 'hello')")
            TASBIH_MIGRATION_SQL.forEach { sql ->
                assertFalse(sql.contains("period_entries"))
                assertFalse(sql.contains("mood_entries"))
                assertFalse(sql.contains("symptom_entries"))
                assertFalse(sql.contains("sleep_entries"))
                assertFalse(sql.contains("memories"))
                assertFalse(sql.contains("companion_messages"))
                assertFalse(sql.contains("DROP", ignoreCase = true))
                statement.execute(sql)
            }
            statement.execute(
                "INSERT INTO tasbih_dhikr (label, arabic, transliteration, meaning, targetCount, presetKey, createdAt, sortOrder) " +
                    "VALUES ('SubhanAllah', NULL, NULL, NULL, 33, 'subhanallah', 10, 0)"
            )
            statement.execute(
                """INSERT INTO tasbih_session (dhikrId, "count", targetCount, startedAt, targetReachedAt, endedAt, updatedAt, lastIncrementAt)
                   VALUES (1, 4, 33, 10, NULL, NULL, 12, 12)"""
            )
            statement.execute("INSERT INTO tasbih_daily (day, dhikrId, total) VALUES ('2026-12-30', 1, 4)")
        }
        fun query(sql: String): String {
            connection.createStatement().use { statement ->
                statement.executeQuery(sql).use { rows ->
                    assertTrue(rows.next())
                    return rows.getString(1)
                }
            }
        }
        assertEquals("keep", query("SELECT notes FROM period_entries WHERE id = 1"))
        assertEquals("calm", query("SELECT mood FROM mood_entries WHERE id = 2"))
        assertEquals("hello", query("SELECT text FROM companion_messages WHERE id = 3"))
        assertEquals("4", query("""SELECT "count" FROM tasbih_session WHERE dhikrId = 1"""))
        connection.close()
    }
}
