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
            statement.execute("INSERT INTO memories (photoPath, memoryDate, caption) VALUES ('memories/old.jpg', '2024-01-02', 'keep')")
            statement.execute("INSERT INTO special_dates (title, date, type) VALUES ('A date', '2024-06-01', 'custom')")
            MEMORY_MIGRATION_SQL.forEach { sql ->
                assertFalse(sql.contains("DROP", ignoreCase = true))
                assertFalse(sql.contains("period_entries"))
                statement.execute(sql)
            }
            statement.execute("INSERT INTO albums (name, description, createdAt) VALUES ('Trip', '', 1)")
        }
        connection.createStatement().use { statement ->
            statement.executeQuery("SELECT caption, title, favourite FROM memories WHERE id = 1").use { rows ->
                assertTrue(rows.next())
                assertEquals("keep", rows.getString(1))
                assertEquals("", rows.getString(2))
                assertEquals(0, rows.getInt(3))
            }
        }
        connection.createStatement().use { statement ->
            statement.executeQuery("SELECT reminderEnabled FROM special_dates WHERE id = 1").use { rows ->
                assertTrue(rows.next())
                assertEquals(0, rows.getInt(1))
            }
        }
        connection.close()
    }
}
