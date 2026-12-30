package com.example.myloveapp.data

import java.sql.DriverManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SleepCareMigrationTest {
    @Test
    fun migrationKeepsSleepRowsAndDoesNotDropOtherTables() {
        val connection = DriverManager.getConnection("jdbc:sqlite::memory:")
        connection.createStatement().use { statement ->
            statement.execute(
                """
                CREATE TABLE sleep_entries (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    bedtime TEXT NOT NULL,
                    wakeTime TEXT NOT NULL,
                    quality INTEGER,
                    notes TEXT
                )
                """.trimIndent()
            )
            statement.execute("CREATE TABLE period_entries (id INTEGER PRIMARY KEY NOT NULL, note TEXT)")
            statement.execute("INSERT INTO sleep_entries (bedtime, wakeTime, quality, notes) VALUES ('2026-04-01T23:00', '2026-04-02T07:00', 4, 'kept')")
            statement.execute("INSERT INTO period_entries (id, note) VALUES (1, 'period')")
            SLEEP_CARE_MIGRATION_SQL.forEach { sql ->
                assertFalse(sql.contains("period_entries"))
                assertFalse(sql.contains("companion_messages"))
                assertFalse(sql.contains("memories"))
                statement.execute(sql)
            }
            statement.execute("INSERT INTO sleep_entries (bedtime, wakeTime, quality, notes) VALUES ('2026-04-02T23:30', NULL, NULL, NULL)")
            statement.execute("INSERT INTO care_reminders (title, description, minutes, daysMask, enabled) VALUES ('Walk', '', 540, 127, 1)")
        }
        connection.createStatement().use { statement ->
            statement.executeQuery("SELECT bedtime, wakeTime, quality, notes FROM sleep_entries WHERE id = 1").use { rows ->
                assertTrue(rows.next())
                assertEquals("2026-04-01T23:00", rows.getString(1))
                assertEquals("2026-04-02T07:00", rows.getString(2))
                assertEquals(4, rows.getInt(3))
                assertEquals("kept", rows.getString(4))
            }
        }
        connection.createStatement().use { statement ->
            statement.executeQuery("SELECT wakeTime FROM sleep_entries WHERE id = 2").use { rows ->
                assertTrue(rows.next())
                rows.getString(1)
                assertTrue(rows.wasNull())
            }
        }
        connection.createStatement().use { statement ->
            statement.executeQuery("SELECT note FROM period_entries WHERE id = 1").use { rows ->
                assertTrue(rows.next())
                assertEquals("period", rows.getString(1))
            }
        }
        connection.close()
    }
}
