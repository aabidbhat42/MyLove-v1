# Database Migration Strategy

## Current state
- Database version: 1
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
