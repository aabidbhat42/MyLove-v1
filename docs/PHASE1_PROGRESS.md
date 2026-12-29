# Phase 1 Progress

## Completed so far
- Project structure + Gradle
- Navigation shell (5 destinations) with proper current-route tracking and single-top navigation
- Theme with color tokens + typography scale
- AI provider abstraction (Hugging Face / Qwen2.5 direction, no DeepSeek)
- Room database skeleton with core entities:
  - PeriodEntry, SymptomEntry, MoodEntry, SleepEntry, Memory, SpecialDate
- Type converters for LocalDate / LocalDateTime (Converters.kt)
- Hilt DatabaseModule + PreferencesModule
- GitHub Actions CI workflow (updated to use gradle/actions/setup-gradle so it no longer depends on the local wrapper)
- Settings screen foundation (profile, privacy, AI, theme sections)
- Basic DAOs (PeriodDao, SymptomDao, MoodDao) wired into AppDatabase
- HomeScreen placeholder with greeting and overview structure
- Onboarding screen (simple welcome + get started)
- Reusable state components: LoadingState, EmptyState, ErrorState
- gradle.properties with AndroidX enabled
- DataStore UserPreferences for onboarding persistence
- Navigation skips onboarding if already completed
- MyLoveApplication with @HiltAndroidApp
- themes.xml (light + night) referenced by AndroidManifest
- AndroidManifest cleaned of missing launcher icon references

## Remaining for Phase 1
- Proper Gradle wrapper files (generate via Android Studio or `gradle wrapper` once the project is open)
- Additional reusable components (cards, sheets)
- Basic unit tests for preferences / navigation
- Launcher icons (can be added later via Android Studio)

## Known CI note
CI failed on missing mipmap/ic_launcher and Theme.MyLove. Themes added and icon references removed. New runs should succeed if no further resource or compile issues remain.
