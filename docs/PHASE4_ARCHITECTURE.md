# Phase 4 — Architecture

Documentation only. This audit does not add a table, a dependency, or a screen.

## Fit to the current app

The app is MVVM. Compose screens talk to Hilt view models. Repositories own Room and DataStore. `AppDatabase` is version 2 with `exportSchema = true` and `MIGRATION_1_2`. Destructive migration is forbidden.

Islamic content gets its own package, `com.example.myloveapp.islam`, which today contains only `IslamScreen`. It must not import the Hugging Face provider. The companion may later depend on a read-only Islamic repository. The Islamic package must not depend on the companion.

## Future data, not created yet

The next schema change, when implementation starts, becomes version 3 or later. Each step gets its own `Migration`. None of these tables exist now.

### Bundled reference text

Read-only. Loaded from an asset or from Room rows inserted once from that asset. User edits are impossible.

`quran_ayah`

- `surah` integer, `ayah` integer, primary key `(surah, ayah)`
- `uthmani` text, verbatim
- `textSource` constant, for example `tanzil-uthmani`
- `textVersion` string from the file header

`quran_surah`

- `number` primary key
- `arabicName`, `englishName`, `ayahCount`
- names come from the same Tanzil metadata if it is included in the licensed file. Otherwise English surah names wait. Do not invent a translation of the surah name from the model.

Search index, only if a second licensed Tanzil edition is added:

- `surah`, `ayah`, `searchText`
- used for matching, never for display

### User data

`quran_bookmark`

- `id`, `surah`, `ayah`, `createdAt`

`quran_progress`

- one row: `surah`, `ayah`, `updatedAt`

`tasbih_counter`

- `id`, `label`, `targetCount`, `currentCount`, `updatedAt`

`hadith_bookmark` and `dua_bookmark` are added only with the feature that has a cleared source. Do not create empty hadith or dua tables in the first code change.

### Preferences in the existing DataStore

- calculation method id
- Asr madhhab: `SHAFI` or `HANAFI`
- manual latitude, longitude, and a timezone id
- whether to use the device location
- minute offsets per prayer, default zero, because mosques differ
- selected translation id, empty until one is licensed
- selected reciter id, empty until one is licensed

Prayer times are computed, not stored as authority. A one-day cache in memory is enough. Do not treat a cached timetable as a downloaded religious text.

## Repositories

- `QuranRepository` reads bundled ayahs and writes bookmarks and progress.
- `PrayerRepository` reads settings and calls Adhan. It returns a result object that includes the method name and a disclaimer flag. It returns a typed error when coordinates are missing.
- `TasbihRepository` reads and writes counters.
- `HadithRepository` and `DuaRepository` are not created until a source is approved. A stub that returns fake rows is forbidden.

## UI

Replace the coming-soon card on `IslamScreen` with a list only when the first real feature exists. Until then the card stays. Planned destinations, as later increments, not as empty screens now:

- Quran
- Prayer times
- Tasbih
- Hadith
- Duas

Material 3, the existing theme, and the existing navigation shell. No new font until a Quran font’s licence is checked. The platform Arabic font is enough for the first reader.

## Prayer calculation rules

- Dependency in use: `com.batoulapps.adhan:adhan2-jvm:0.0.5`. Newest adhan2 is 0.0.7 and needs Kotlin 2.4, which this project does not use. The library publishes no Android variant, so the JVM artifact is required.
- Default method: Muslim World League. Default Asr: Shafi. Both are settings, not a claim about the user’s school.
- Manual location is always available.
- No location permission is added until the prayer screen exists, and denying it must leave manual entry working.
- High-latitude or invalid results surface the library failure. The app does not invent a time.
- The screen copy states that the times follow the selected method and are not universally authoritative.

## AI retrieval, later

Keep `IntentRouter.isReligious` as a block. A future tool may run only after `QuranRepository` can find an ayah by reference. The tool returns the stored text and the source fields. It does not call the model to fill a missing ayah. Hadith and dua tools wait for their repositories. A request for a ruling still returns the block, even if a related ayah exists.

## What can be reused now

- `IslamScreen` and `Screen.Islam` in `MyLoveNavHost`.
- Room, Hilt `DatabaseModule`, and the migration notes in `docs/DATABASE_MIGRATION_STRATEGY.md`.
- `UserPreferences` for new keys. Do not overload the AI consent keys.
- The religious block and its unit tests in `IntentRouter` and `CompanionInteractorTest`.
- Material 3 cards, the theme, and the existing test style.

## What must not be reused blindly

- Anything from MyLoveApp2. It is a different repository. Its Quran or prayer files were not audited here.
- Scraped hadith JSON, Tanzil translation packs, and community Quran APIs whose Unlicense covers only the code.

## Implementation sequence

1. Audit documents. This commit. No code.
2. Prayer settings and Adhan calculation, with unit tests for method, Hanafi Asr, missing location, and manual coordinates. No notification yet.
3. Tasbih counter in Room, including reset and process restart. No imported dua text.
4. Tanzil Arabic asset, checksum recorded, reader, surah and ayah navigation, and Arabic search. Tests assert the file was not altered and that a known ayah matches the asset exactly.
5. Bookmarks and reading progress.
6. One English translation, only after that edition is named and licensed in an update to the data-source audit.
7. Audio cache, only after a reciter is licensed, with a delete control.
8. Hadith, only after a permitted source. Grades stay tied to the named scholar.
9. Duas, starting from Quran ayahs already in the Tanzil asset, then any later permitted hadith text. No Hisnul Muslim copy before permission.
10. Companion retrieval against those tables, still refusing fatwa and still refusing any answer that is not a stored row.

Each of steps 2–10 is a separate commit with its own migration if the schema changes, and with `assembleDebug`, `testDebugUnitTest`, and `lintDebug`.
