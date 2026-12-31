# MyLove v1

Premium private Android companion application.

**Repository:** https://github.com/aabidbhat42/MyLove-v1  
**Active branch:** `rebuild/mylove-v1`

## Status

### Phase 0 — Complete
Legacy assessment, product specification, architecture, design system, and privacy plan documented in `/docs`.

### Phase 1 — Foundation
- Kotlin, Jetpack Compose, Material 3, Hilt, Room, and DataStore
- Navigation shell with Home, Islam, Cycle, Memories, and Settings
- Application ID `com.example.myloveapp`

### Phase 4 — Islam section, closed with limits
- Prayer times, Tasbih, Tanzil Arabic Quran, ClearQuran English text and English audio
- HadeethEnc Hadith library
- A short duas section from the Quran text already in the app and from HadeethEnc
- Arabic recitation and Hisn al-Muslim are not included. See `docs/PHASE4_PROGRESS.md`.

### Phase 5 — Memories
- Private photo journal, albums, search, and special dates.
- Photos are copied into app-private storage. Android backup stays off.
- See `docs/PHASE5_PROGRESS.md`.

### Phase 6 — Everyday care
- Sleep journal, bedtime and wake reminders, hydration reminders, optional prayer reminders, and personal reminders.
- Home shows prayer, cycle, sleep, and the next reminder when that information exists. Cards can be hidden.
- See `docs/PHASE6_PROGRESS.md`.

### Phase 7 — Companion context and verified lookup
- Optional, separate consent for cycle, mood, sleep, and memory context. All stay off until enabled.
- Quran, Hadith, and dua answers are read from the bundled files. Fatwas and tafsir are refused.
- See `docs/PHASE7_PROGRESS.md`. Device checks are still open.

### Phase 8 — Release audit, not closed
- Repository audit and an unsigned release build. Phone checks for Phases 5–8 are still open.
- Not published. See `docs/PHASE8_PROGRESS.md` and `docs/RELEASE_READINESS_CHECKLIST.md`.

### Cycle
- The cycle section now keeps a local history profile, daily check-ins, a median-and-range estimate, and labelled fertile-window estimates. Phone checks are still open. See `docs/ADVANCED_CYCLE_SYSTEM.md`.

### Prayer and on-device model
- Device location now requests a fresh fix and can fall back to saved coordinates. Cycle logging uses the selected date and reports what happened.
- The default companion model is an on-device download, not a Hugging Face token. Phone checks are still open. See `docs/LOCAL_AI_MODEL.md` and `docs/UI_REDESIGN_DEVICE_TEST_CHECKLIST.md`.
- Automated checks for `6fc4d5a` passed: https://github.com/aabidbhat42/MyLove-v1/actions/runs/52742779319. That debug APK was signed with a one-off runner key. A later debug APK uses a different certificate. Do not install one over the other. See `docs/CI_DEBUG_SIGNING.md`. The release APK in that run is unsigned.

Open the project in Android Studio, sync Gradle, and run.

## Principles
Local-first. No mandatory account. Privacy by design. Verified Islamic content. Deterministic cycle engine. Consent-gated AI.

Legacy reference: https://github.com/aabidbhat42/MyLoveApp2
