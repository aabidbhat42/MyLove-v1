package com.example.myloveapp.data

import java.sql.DriverManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DuaMigrationTest {
    @Test
    fun migrationAddsDuaBookmarksWithoutTouchingExistingRows() {
        val connection = DriverManager.getConnection("jdbc:sqlite::memory:")
        connection.createStatement().use { statement ->
            statement.execute("CREATE TABLE hadith_bookmark (hadithId INTEGER PRIMARY KEY NOT NULL, createdAt INTEGER NOT NULL)")
            statement.execute("INSERT INTO hadith_bookmark (hadithId, createdAt) VALUES (2750, 4)")
            DUA_MIGRATION_SQL.forEach { sql ->
                assertFalse(sql.contains("hadith_bookmark"))
                assertFalse(sql.contains("DROP", ignoreCase = true))
                statement.execute(sql)
            }
            statement.execute("INSERT INTO dua_bookmark (duaKey, createdAt) VALUES ('quran-2-201', 8)")
        }
        connection.createStatement().use { statement ->
            statement.executeQuery("SELECT createdAt FROM hadith_bookmark WHERE hadithId = 2750").use { rows ->
                assertTrue(rows.next())
                assertEquals(4, rows.getInt(1))
            }
        }
        connection.createStatement().use { statement ->
            statement.executeQuery("SELECT duaKey FROM dua_bookmark").use { rows ->
                assertTrue(rows.next())
                assertEquals("quran-2-201", rows.getString(1))
            }
        }
        connection.close()
    }
}
