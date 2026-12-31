package com.example.myloveapp.data

import java.sql.DriverManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CycleMigrationTest {
    @Test
    fun migrationKeepsPeriodRowsAndAddsCycleTables() {
        val connection = DriverManager.getConnection("jdbc:sqlite::memory:")
        connection.createStatement().use { statement ->
            statement.execute(
                """
                CREATE TABLE period_entries (
                    id INTEGER PRIMARY KEY NOT NULL,
                    startDate TEXT NOT NULL,
                    endDate TEXT,
                    flowIntensity TEXT,
                    notes TEXT
                )
                """.trimIndent()
            )
            statement.execute(
                """
                CREATE TABLE symptom_entries (
                    id INTEGER PRIMARY KEY NOT NULL,
                    date TEXT NOT NULL,
                    symptomType TEXT NOT NULL,
                    severity INTEGER NOT NULL,
                    notes TEXT
                )
                """.trimIndent()
            )
            statement.execute("INSERT INTO period_entries (id, startDate, endDate, flowIntensity, notes) VALUES (7, '2026-05-01', '2026-05-05', 'medium', 'kept')")
            statement.execute("INSERT INTO symptom_entries (id, date, symptomType, severity, notes) VALUES (3, '2026-05-02', 'cramps', 4, 'local')")
            CYCLE_MIGRATION_SQL.forEach { sql ->
                assertFalse(sql.contains("DROP TABLE `period_entries`"))
                assertFalse(sql.contains("DROP TABLE `symptom_entries`"))
                statement.execute(sql)
            }
        }
        connection.createStatement().use { statement ->
            statement.executeQuery("SELECT startDate, notes, datesExact FROM period_entries WHERE id = 7").use { rows ->
                assertTrue(rows.next())
                assertEquals("2026-05-01", rows.getString(1))
                assertEquals("kept", rows.getString(2))
                assertEquals(1, rows.getInt(3))
            }
        }
        connection.createStatement().use { statement ->
            statement.executeQuery("SELECT symptomType, timeLabel FROM symptom_entries WHERE id = 3").use { rows ->
                assertTrue(rows.next())
                assertEquals("cramps", rows.getString(1))
                rows.getString(2)
                assertTrue(rows.wasNull())
            }
        }
        connection.createStatement().use { statement ->
            statement.execute("INSERT INTO daily_checkins (date, travel, illness) VALUES ('2026-05-03', 0, 0)")
            statement.execute("INSERT INTO cycle_profile (id, onboardingCompleted, onboardingSkipped, datesAreApproximate, wantPredictions, wantFertile, wantSymptoms, wantCheckIns, remindersEnabled, remindPeriod, remindDailyLog, remindMedication, remindCheckIn, reminderMinutes, reminderWording) VALUES (1, 0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 540, 'Open MyLove for a private reminder.')")
            statement.executeQuery("SELECT notes FROM period_entries WHERE id = 7").use { rows ->
                assertTrue(rows.next())
                assertEquals("kept", rows.getString(1))
            }
        }
        connection.close()
    }

    @Test
    fun loggingMigrationKeepsCheckInsAndAddsOptionalFields() {
        val connection = DriverManager.getConnection("jdbc:sqlite::memory:")
        connection.createStatement().use { statement ->
            statement.execute(
                """
                CREATE TABLE symptom_entries (
                    id INTEGER PRIMARY KEY NOT NULL,
                    date TEXT NOT NULL,
                    symptomType TEXT NOT NULL,
                    severity INTEGER NOT NULL,
                    notes TEXT,
                    timeLabel TEXT,
                    durationMinutes INTEGER
                )
                """.trimIndent()
            )
            statement.execute(
                """
                CREATE TABLE daily_checkins (
                    date TEXT NOT NULL,
                    flow TEXT,
                    pain INTEGER,
                    energy TEXT,
                    discharge TEXT,
                    sleepQuality INTEGER,
                    appetite TEXT,
                    exercise TEXT,
                    wellbeing INTEGER,
                    medication TEXT,
                    supplements TEXT,
                    activityNote TEXT,
                    travel INTEGER NOT NULL,
                    illness INTEGER NOT NULL,
                    stress INTEGER,
                    sleepMinutes INTEGER,
                    notes TEXT,
                    ovulationTest TEXT,
                    PRIMARY KEY(date)
                )
                """.trimIndent()
            )
            statement.execute("INSERT INTO symptom_entries (id, date, symptomType, severity, notes) VALUES (3, '2026-05-02', 'cramps', 4, 'local')")
            statement.execute("INSERT INTO daily_checkins (date, flow, travel, illness, notes) VALUES ('2026-05-02', 'medium', 0, 0, 'kept')")
            CYCLE_LOGGING_MIGRATION_SQL.forEach { sql ->
                assertFalse(sql.contains("DROP TABLE"))
                statement.execute(sql)
            }
            statement.executeQuery("SELECT notes, ongoing FROM symptom_entries WHERE id = 3").use { rows ->
                assertTrue(rows.next())
                assertEquals("local", rows.getString(1))
                assertEquals(0, rows.getInt(2))
            }
            statement.executeQuery("SELECT notes, hydration, basalTemperatureC, sexualActivity FROM daily_checkins").use { rows ->
                assertTrue(rows.next())
                assertEquals("kept", rows.getString(1))
                rows.getString(2)
                assertTrue(rows.wasNull())
                rows.getString(3)
                assertTrue(rows.wasNull())
                rows.getString(4)
                assertTrue(rows.wasNull())
            }
        }
        connection.close()
    }
}
