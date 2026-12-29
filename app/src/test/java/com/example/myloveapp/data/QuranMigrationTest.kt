package com.example.myloveapp.data

import java.sql.DriverManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranMigrationTest {
    @Test
    fun migrationAddsQuranUserTablesWithoutTouchingExistingRows() {
        val connection = DriverManager.getConnection("jdbc:sqlite::memory:")
        connection.createStatement().use { statement ->
            statement.execute("CREATE TABLE period_entries (id INTEGER PRIMARY KEY NOT NULL, notes TEXT)")
            statement.execute("CREATE TABLE tasbih_session (id INTEGER PRIMARY KEY NOT NULL, count INTEGER NOT NULL)")
            statement.execute("CREATE TABLE companion_messages (id INTEGER PRIMARY KEY NOT NULL, text TEXT)")
            statement.execute("INSERT INTO period_entries (id, notes) VALUES (1, 'keep')")
            statement.execute("INSERT INTO tasbih_session (id, count) VALUES (4, 33)")
            statement.execute("INSERT INTO companion_messages (id, text) VALUES (3, 'hello')")
            QURAN_MIGRATION_SQL.forEach { sql ->
                assertFalse(sql.contains("period_entries"))
                assertFalse(sql.contains("tasbih_"))
                assertFalse(sql.contains("companion_messages"))
                assertFalse(sql.contains("DROP", ignoreCase = true))
                statement.execute(sql)
            }
            statement.execute("INSERT INTO quran_bookmark (surah, ayah, createdAt) VALUES (2, 255, 10)")
            statement.execute("INSERT INTO quran_progress (id, surah, ayah, updatedAt) VALUES (1, 18, 1, 11)")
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
        assertEquals("33", query("""SELECT "count" FROM tasbih_session WHERE id = 4"""))
        assertEquals("hello", query("SELECT text FROM companion_messages WHERE id = 3"))
        assertEquals("255", query("SELECT ayah FROM quran_bookmark WHERE surah = 2"))
        assertEquals("18", query("SELECT surah FROM quran_progress WHERE id = 1"))
        connection.close()
    }
}
