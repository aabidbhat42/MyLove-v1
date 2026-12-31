package com.example.myloveapp.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `companion_messages` (
                `id` INTEGER NOT NULL,
                `author` TEXT NOT NULL,
                `text` TEXT NOT NULL,
                `interrupted` INTEGER NOT NULL,
                `createdAt` INTEGER NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
    }
}


val TASBIH_MIGRATION_SQL = listOf(
    """
    CREATE TABLE IF NOT EXISTS `tasbih_dhikr` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `label` TEXT NOT NULL,
        `arabic` TEXT,
        `transliteration` TEXT,
        `meaning` TEXT,
        `targetCount` INTEGER NOT NULL,
        `presetKey` TEXT,
        `createdAt` INTEGER NOT NULL,
        `sortOrder` INTEGER NOT NULL
    )
    """.trimIndent(),
    """
    CREATE TABLE IF NOT EXISTS `tasbih_session` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `dhikrId` INTEGER NOT NULL,
        `count` INTEGER NOT NULL,
        `targetCount` INTEGER NOT NULL,
        `startedAt` INTEGER NOT NULL,
        `targetReachedAt` INTEGER,
        `endedAt` INTEGER,
        `updatedAt` INTEGER NOT NULL,
        `lastIncrementAt` INTEGER
    )
    """.trimIndent(),
    """
    CREATE TABLE IF NOT EXISTS `tasbih_daily` (
        `day` TEXT NOT NULL,
        `dhikrId` INTEGER NOT NULL,
        `total` INTEGER NOT NULL,
        PRIMARY KEY(`day`, `dhikrId`)
    )
    """.trimIndent()
)

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        TASBIH_MIGRATION_SQL.forEach { statement -> db.execSQL(statement) }
    }
}


val QURAN_MIGRATION_SQL = listOf(
    """
    CREATE TABLE IF NOT EXISTS `quran_bookmark` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `surah` INTEGER NOT NULL,
        `ayah` INTEGER NOT NULL,
        `createdAt` INTEGER NOT NULL
    )
    """.trimIndent(),
    """
    CREATE UNIQUE INDEX IF NOT EXISTS `index_quran_bookmark_surah_ayah` ON `quran_bookmark` (`surah`, `ayah`)
    """.trimIndent(),
    """
    CREATE TABLE IF NOT EXISTS `quran_progress` (
        `id` INTEGER NOT NULL,
        `surah` INTEGER NOT NULL,
        `ayah` INTEGER NOT NULL,
        `updatedAt` INTEGER NOT NULL,
        PRIMARY KEY(`id`)
    )
    """.trimIndent()
)

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        QURAN_MIGRATION_SQL.forEach { statement -> db.execSQL(statement) }
    }
}


val HADITH_MIGRATION_SQL = listOf(
    """
    CREATE TABLE IF NOT EXISTS `hadith_bookmark` (
        `hadithId` INTEGER NOT NULL,
        `createdAt` INTEGER NOT NULL,
        PRIMARY KEY(`hadithId`)
    )
    """.trimIndent()
)

val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        HADITH_MIGRATION_SQL.forEach { statement -> db.execSQL(statement) }
    }
}


val DUA_MIGRATION_SQL = listOf(
    """
    CREATE TABLE IF NOT EXISTS `dua_bookmark` (
        `duaKey` TEXT NOT NULL,
        `createdAt` INTEGER NOT NULL,
        PRIMARY KEY(`duaKey`)
    )
    """.trimIndent()
)

val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        DUA_MIGRATION_SQL.forEach { statement -> db.execSQL(statement) }
    }
}


val MEMORY_MIGRATION_SQL = listOf(
    "ALTER TABLE `memories` ADD COLUMN `title` TEXT NOT NULL DEFAULT ''",
    "ALTER TABLE `memories` ADD COLUMN `tags` TEXT NOT NULL DEFAULT ''",
    "ALTER TABLE `memories` ADD COLUMN `favourite` INTEGER NOT NULL DEFAULT 0",
    "ALTER TABLE `memories` ADD COLUMN `contentHash` TEXT NOT NULL DEFAULT ''",
    "CREATE INDEX IF NOT EXISTS `index_memories_albumId` ON `memories` (`albumId`)",
    "CREATE INDEX IF NOT EXISTS `index_memories_memoryDate` ON `memories` (`memoryDate`)",
    """
    CREATE TABLE IF NOT EXISTS `albums` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `name` TEXT NOT NULL,
        `description` TEXT NOT NULL DEFAULT '',
        `coverMemoryId` INTEGER,
        `createdAt` INTEGER NOT NULL
    )
    """.trimIndent(),
    "CREATE UNIQUE INDEX IF NOT EXISTS `index_albums_name` ON `albums` (`name`)",
    "ALTER TABLE `special_dates` ADD COLUMN `reminderEnabled` INTEGER NOT NULL DEFAULT 0",
    "ALTER TABLE `special_dates` ADD COLUMN `reminderDaysBefore` INTEGER NOT NULL DEFAULT 0",
    "ALTER TABLE `special_dates` ADD COLUMN `linkedMemoryId` INTEGER",
    "ALTER TABLE `special_dates` ADD COLUMN `linkedAlbumId` INTEGER",
    "ALTER TABLE `special_dates` ADD COLUMN `coverPath` TEXT"
)

val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        MEMORY_MIGRATION_SQL.forEach { statement -> db.execSQL(statement) }
    }
}


val SLEEP_CARE_MIGRATION_SQL = listOf(
    """
    CREATE TABLE IF NOT EXISTS `sleep_entries_new` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `bedtime` TEXT NOT NULL,
        `wakeTime` TEXT,
        `quality` INTEGER,
        `notes` TEXT
    )
    """.trimIndent(),
    """
    INSERT INTO `sleep_entries_new` (`id`, `bedtime`, `wakeTime`, `quality`, `notes`)
    SELECT `id`, `bedtime`, `wakeTime`, `quality`, `notes` FROM `sleep_entries`
    """.trimIndent(),
    "DROP TABLE `sleep_entries`",
    "ALTER TABLE `sleep_entries_new` RENAME TO `sleep_entries`",
    """
    CREATE TABLE IF NOT EXISTS `care_reminders` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `title` TEXT NOT NULL,
        `description` TEXT NOT NULL,
        `minutes` INTEGER NOT NULL,
        `daysMask` INTEGER NOT NULL,
        `enabled` INTEGER NOT NULL
    )
    """.trimIndent()
)

val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        SLEEP_CARE_MIGRATION_SQL.forEach { statement -> db.execSQL(statement) }
    }
}


val CYCLE_MIGRATION_SQL = listOf(
    "ALTER TABLE `period_entries` ADD COLUMN `datesExact` INTEGER NOT NULL DEFAULT 1",
    "ALTER TABLE `symptom_entries` ADD COLUMN `timeLabel` TEXT",
    "ALTER TABLE `symptom_entries` ADD COLUMN `durationMinutes` INTEGER",
    """
    CREATE TABLE IF NOT EXISTS `daily_checkins` (
        `date` TEXT NOT NULL,
        `flow` TEXT,
        `pain` INTEGER,
        `energy` TEXT,
        `discharge` TEXT,
        `sleepQuality` INTEGER,
        `appetite` TEXT,
        `exercise` TEXT,
        `wellbeing` INTEGER,
        `medication` TEXT,
        `supplements` TEXT,
        `activityNote` TEXT,
        `travel` INTEGER NOT NULL,
        `illness` INTEGER NOT NULL,
        `stress` INTEGER,
        `sleepMinutes` INTEGER,
        `notes` TEXT,
        `ovulationTest` TEXT,
        PRIMARY KEY(`date`)
    )
    """.trimIndent(),
    """
    CREATE TABLE IF NOT EXISTS `cycle_profile` (
        `id` INTEGER NOT NULL,
        `onboardingCompleted` INTEGER NOT NULL,
        `onboardingSkipped` INTEGER NOT NULL,
        `typicalCycleLength` INTEGER,
        `typicalPeriodLength` INTEGER,
        `regularity` TEXT,
        `datesAreApproximate` INTEGER NOT NULL,
        `birthYear` INTEGER,
        `ageAtMenarche` INTEGER,
        `periodsRecentlyChanged` INTEGER,
        `usualFlow` TEXT,
        `spottingBetween` INTEGER,
        `periodsPainful` INTEGER,
        `significantPms` INTEGER,
        `pcosReported` INTEGER,
        `endometriosisReported` INTEGER,
        `thyroidReported` INTEGER,
        `otherCondition` TEXT,
        `hormonalContraception` TEXT,
        `otherMedication` TEXT,
        `recentPregnancy` INTEGER,
        `postpartumOrBreastfeeding` INTEGER,
        `wantPredictions` INTEGER NOT NULL,
        `wantFertile` INTEGER NOT NULL,
        `wantSymptoms` INTEGER NOT NULL,
        `wantCheckIns` INTEGER NOT NULL,
        `remindersEnabled` INTEGER NOT NULL,
        `remindPeriod` INTEGER NOT NULL,
        `remindDailyLog` INTEGER NOT NULL,
        `remindMedication` INTEGER NOT NULL,
        `remindCheckIn` INTEGER NOT NULL,
        `reminderMinutes` INTEGER NOT NULL,
        `reminderWording` TEXT NOT NULL,
        PRIMARY KEY(`id`)
    )
    """.trimIndent()
)

val MIGRATION_8_9 = object : Migration(8, 9) {
    override fun migrate(db: SupportSQLiteDatabase) {
        CYCLE_MIGRATION_SQL.forEach { statement -> db.execSQL(statement) }
    }
}

val CYCLE_LOGGING_MIGRATION_SQL = listOf(
    "ALTER TABLE `symptom_entries` ADD COLUMN `ongoing` INTEGER NOT NULL DEFAULT 0",
    "ALTER TABLE `daily_checkins` ADD COLUMN `hydration` TEXT",
    "ALTER TABLE `daily_checkins` ADD COLUMN `basalTemperatureC` REAL",
    "ALTER TABLE `daily_checkins` ADD COLUMN `sexualActivity` TEXT",
    "ALTER TABLE `daily_checkins` ADD COLUMN `ovulationObservation` TEXT",
    """
    CREATE TABLE IF NOT EXISTS `custom_symptoms` (
        `key` TEXT NOT NULL,
        `label` TEXT NOT NULL,
        `category` TEXT NOT NULL,
        PRIMARY KEY(`key`)
    )
    """.trimIndent(),
    """
    CREATE TABLE IF NOT EXISTS `symptom_favourites` (
        `key` TEXT NOT NULL,
        PRIMARY KEY(`key`)
    )
    """.trimIndent()
)

val MIGRATION_9_10 = object : Migration(9, 10) {
    override fun migrate(db: SupportSQLiteDatabase) {
        CYCLE_LOGGING_MIGRATION_SQL.forEach { statement -> db.execSQL(statement) }
    }
}
