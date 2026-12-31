# Database Migration Strategy

## Current state
- Database version in `AppDatabase`: 10. The list below was written at version 4 and was not rewritten. Version 9 and 10 are the cycle migrations in `Migrations.kt`. There is still no destructive fallback.
- `exportSchema = true` on `AppDatabase`
- No destructive migration is enabled

## Rules
1. Every schema change increments the database version.
2. A corresponding `Migration` object must be written and registered in `DatabaseModule.provideAppDatabase`.
3. Schema JSON is exported under `app/schemas/` when the project is built with the Room schema location configured.
4. Destructive fallbacks are not permitted for production builds.
5. Data loss is only acceptable in explicit, user-initiated reset flows.

## Schema location
Configured in `app/build.gradle.kts`:
```kotlin
javaCompileOptions {
    annotationProcessorOptions {
        arguments["room.schemaLocation"] = "$projectDir/schemas"
    }
}
```

## Version history
- v1: Initial entities (PeriodEntry, SymptomEntry, MoodEntry, SleepEntry, Memory, SpecialDate)
  - PeriodEntry includes flowIntensity and notes
  - SymptomEntry includes notes
  - MoodEntry includes notes

## Phase 2 note
Flow intensity logging and symptom/mood notes were implemented against existing v1 columns. No migration was required and the database version remains 1.

- v2: Added `companion_messages` for the on-device companion transcript.
  - Columns: id (primary key, assigned by the app), author, text, interrupted, createdAt
  - Migration `MIGRATION_1_2` creates the table only. Existing rows in other tables are not changed.
  - No destructive migration.


- v3: Added Tasbih tables.
  - `tasbih_dhikr`: label, optional Arabic, transliteration, meaning, target, preset key
  - `tasbih_session`: open or closed round, count, target, start, target-reached time, end time
  - `tasbih_daily`: day and dhikr totals
  - Migration `MIGRATION_2_3` creates only those tables. Other tables are not read or changed.


- v4: Added Quran user data.
  - `quran_bookmark`: surah, ayah, created time. The Arabic text is not copied into this table.
  - `quran_progress`: one row for the last-read surah and ayah.
  - Migration `MIGRATION_3_4` creates only those objects. The Tanzil text stays in app assets.

- v5: Added Hadith bookmarks.
  - `hadith_bookmark`: HadeethEnc id and created time. The Hadith text stays in the bundled SQLite files.
  - Migration `MIGRATION_4_5` creates only that table.

- v6: Added dua bookmarks.
  - `dua_bookmark`: a key such as `quran-2-201` or `hadith-5490`, plus the created time. The dua text is not copied into this table.
  - Migration `MIGRATION_5_6` creates only that table.

- v7: Added memory details, albums, and special-date reminder fields.
  - `memories` gains title, tags, favourite, and contentHash. Existing photo rows stay.
  - `albums` is a new table. Deleting an album does not delete photos unless the user asks.
  - `special_dates` gains reminder fields and optional links. Reminders default off.
  - Migration `MIGRATION_6_7` does not drop or rewrite other tables.

- v8: Sleep sessions can be open, and personal reminders are stored.
  - `sleep_entries.wakeTime` becomes nullable. Existing bedtime, wake time, quality, and notes are copied into a replacement table, then the old table is renamed away. No other table is dropped.
  - `care_reminders` stores a title, private description, time, weekdays, and enabled flag. It starts empty.
  - Migration `MIGRATION_7_8` does not change cycle, companion, Quran, Hadith, Tasbih, memory, or special-date rows.
