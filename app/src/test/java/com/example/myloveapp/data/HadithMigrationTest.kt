package com.example.myloveapp.data

import java.sql.DriverManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HadithMigrationTest {
    @Test
    fun migrationAddsHadithBookmarksWithoutTouchingExistingRows() {
        val connection = DriverManager.getConnection("jdbc:sqlite::memory:")
        connection.createStatement().use { statement ->
            statement.execute("CREATE TABLE quran_bookmark (id INTEGER PRIMARY KEY NOT NULL, surah INTEGER NOT NULL, ayah INTEGER NOT NULL, createdAt INTEGER NOT NULL)")
            statement.execute("INSERT INTO quran_bookmark (id, surah, ayah, createdAt) VALUES (1, 2, 255, 9)")
            HADITH_MIGRATION_SQL.forEach { sql ->
                assertFalse(sql.contains("quran_"))
                assertFalse(sql.contains("DROP", ignoreCase = true))
                statement.execute(sql)
            }
            statement.execute("INSERT INTO hadith_bookmark (hadithId, createdAt) VALUES (2750, 12)")
        }
        connection.createStatement().use { statement ->
            statement.executeQuery("SELECT surah FROM quran_bookmark WHERE id = 1").use { rows ->
                assertTrue(rows.next())
                assertEquals(2, rows.getInt(1))
            }
        }
        connection.createStatement().use { statement ->
            statement.executeQuery("SELECT createdAt FROM hadith_bookmark WHERE hadithId = 2750").use { rows ->
                assertTrue(rows.next())
                assertEquals(12, rows.getInt(1))
            }
        }
        connection.close()
    }
}
