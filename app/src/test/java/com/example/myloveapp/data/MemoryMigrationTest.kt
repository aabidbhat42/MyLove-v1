package com.example.myloveapp.data

import java.sql.DriverManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MemoryMigrationTest {
    @Test
    fun migrationAddsMemoryFieldsWithoutDroppingExistingRows() {
        val connection = DriverManager.getConnection("jdbc:sqlite::memory:")
        connection.createStatement().use { statement ->
            statement.execute(
                """
                CREATE TABLE memories (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    photoPath TEXT NOT NULL,
                    memoryDate TEXT NOT NULL,
                    caption TEXT,
                    location TEXT,
                    occasion TEXT,
                    albumId INTEGER
                )
                """.trimIndent()
            )
            statement.execute(
                """
                CREATE TABLE special_dates (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    title TEXT NOT NULL,
                    date TEXT NOT NULL,
                    type TEXT NOT NULL,
                    recurrence TEXT,
                    description TEXT
                )
                """.trimIndent()
            )
            statement.execute("INSERT INTO memories (photoPath, memoryDate, caption, location, occasion, albumId) VALUES ('memories/old.jpg', '2024-01-02', 'keep', 'home', 'quiet', 4)")
            statement.execute("INSERT INTO special_dates (title, date, type, recurrence, description) VALUES ('A date', '2024-06-01', 'custom', 'annual', 'private note')")
            MEMORY_MIGRATION_SQL.forEach { sql ->
                assertFalse(sql.contains("DROP", ignoreCase = true))
                assertFalse(sql.contains("period_entries"))
                statement.execute(sql)
            }
            statement.execute("INSERT INTO albums (name, description, createdAt) VALUES ('Trip', '', 1)")
        }
        connection.createStatement().use { statement ->
            statement.executeQuery("SELECT photoPath, memoryDate, caption, location, occasion, albumId, title, favourite FROM memories WHERE id = 1").use { rows ->
                assertTrue(rows.next())
                assertEquals("memories/old.jpg", rows.getString(1))
                assertEquals("2024-01-02", rows.getString(2))
                assertEquals("keep", rows.getString(3))
                assertEquals("home", rows.getString(4))
                assertEquals("quiet", rows.getString(5))
                assertEquals(4, rows.getInt(6))
                assertEquals("", rows.getString(7))
                assertEquals(0, rows.getInt(8))
            }
        }
        connection.createStatement().use { statement ->
            statement.executeQuery("SELECT title, date, type, recurrence, description, reminderEnabled FROM special_dates WHERE id = 1").use { rows ->
                assertTrue(rows.next())
                assertEquals("A date", rows.getString(1))
                assertEquals("2024-06-01", rows.getString(2))
                assertEquals("custom", rows.getString(3))
                assertEquals("annual", rows.getString(4))
                assertEquals("private note", rows.getString(5))
                assertEquals(0, rows.getInt(6))
            }
        }
        connection.close()
    }
}
