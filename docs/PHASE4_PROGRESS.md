# Phase 4 progress

**Status: prayer times and Tasbih are implemented. Quran, Hadith, duas, and AI retrieval are not.**

## Prayer times

- Islam tab now calculates Fajr, Sunrise, Dhuhr, Asr, Maghrib, and Isha.
- Library: `com.batoulapps.adhan:adhan2-jvm:0.0.5` (MIT). Maven’s newest `adhan2` is 0.0.7, built for Kotlin 2.4. This app uses Kotlin 2.0.21, so 0.0.5 is the newest release it can compile. The `-jvm` artifact is used because the library does not publish an Android target.
- Methods: Muslim World League (default), Egyptian, Karachi, Umm al-Qura, Dubai, Moonsighting Committee, North America (ISNA), Kuwait, Qatar, Singapore, Turkey.
- Asr is an explicit Shafi'i or Hanafi choice. Default is Shafi'i. Changing the calculation method does not change the Asr choice.
- Manual latitude and longitude are saved in the existing DataStore. Device location is off until the user turns it on, and only then is coarse location permission requested.
- Times use the device timezone. The screen names the method, the Asr setting, and the timezone, and says the times are estimates that can differ from a mosque.
- Missing location, invalid coordinates, and a calculation that cannot produce all six times are shown as errors. No place is invented.
- Unit tests cover the Adhan North America / Hanafi fixture for Raleigh on 12 July 2015, the Hanafi versus Shafi'i Asr gap, preference defaults and persistence, and invalid or missing locations.

## Tasbih

- The Islam tab has a Prayer / Tasbih switch. Prayer calculation is unchanged.
- Tap the counter to add one. The count is large and sits in the lower part of the screen.
- Targets are 33, 99, 100, or a custom number from 1 to 10000. Reaching the target shows a notice and does not reset the count.
- Undo removes only the latest tap. Reset asks first, closes that round, and starts again at zero. Closed rounds stay stored.
- Vibration is off until the user turns it on. It fires only after a tap is saved, not when the screen redraws.
- Presets: SubhanAllah, Alhamdulillah, Allahu Akbar, Astaghfirullah, La ilaha illallah, and a short salawat (Allahumma salli ala Muhammad). Arabic, transliteration, and a plain English meaning are stored. No Quran or Hadith reference is attached.
- Custom dhikr can add an optional Arabic line, transliteration, and English meaning.
- Room is version 3. `MIGRATION_2_3` creates `tasbih_dhikr`, `tasbih_session`, and `tasbih_daily`. It does not change period, mood, symptom, sleep, memory, special-date, or companion tables. Destructive migration is still off.
- Daily totals are kept per dhikr and for the day. Reopening loads the open session and its count.
- The last selected dhikr and the vibration switch are in the existing DataStore.

Debug APK, unit tests, and lint passed on `093979f8b3cdce3f93d5dacb74efc604e759ea50`: https://github.com/aabidbhat42/MyLove-v1/actions/runs/52605610399

## Still not implemented

- Quran text, search, bookmarks, and audio
- Hadith
- Duas and adhkar
- Prayer notifications
- Companion retrieval of religious sources

## Limitations

- No notification or home countdown yet
- Device location uses the last known fix only. There is no continuous tracking and no Play Services dependency
- A phone timezone that does not match the entered coordinates will show times in the phone timezone
- High latitudes can fail for a method on some dates. The screen says so instead of inventing a time
- Calculation was checked against Adhan’s published fixture, not against a local mosque

Debug APK, unit tests, and lint passed on `4fc9dba6907748e3f2125894c8d580daf1bff8bc`: https://github.com/aabidbhat42/MyLove-v1/actions/runs/52601474648


## This commit

Documentation only. No dataset, dependency, schema change, screen change, or companion change.

## Repository findings

- `IslamScreen` is a coming-soon card. Navigation route: `islam`.
- No `app/src/main/assets` directory.
- No Quran, Hadith, dua, tasbih, or prayer source file.
- Room version 2. Tables: period, symptom, mood, sleep, memory, special date, companion messages.
- DataStore holds onboarding and AI consent only.
- `AndroidManifest.xml` has no location permission and `android:allowBackup="false"`.
- Dependencies do not include a prayer library, a media player, or an Islamic SDK.
- The companion blocks religious prompts and is not a retrieval system.
- The legacy MyLoveApp2 note in `docs/PHASE0_LEGACY_ASSESSMENT.md` is historical. Those files are not in this repo and are not cleared for copying.

## Recommended sources

- Arabic Quran: Tanzil, verbatim, CC BY 3.0 plus their notice and link. Not bundled in this commit.
- English, audio, hadith, and dua books: not approved. See `PHASE4_DATA_SOURCE_AUDIT.md`.
- Prayer times: Adhan Kotlin, MIT, on device, when implementation starts.
- Tasbih: local counter only.

## Licensing concerns

- Tanzil translations are non-commercial and are not covered by the Arabic-text licence.
- Quran Foundation content may be displayed through their API. It may not be redistributed as a dataset, and this app has no safe place for an OAuth secret.
- Al Quran Cloud does not give a specific written authorisation. Recitations remain with the reciters.
- sunnah.com forbids scraping and mass reproduction. Scraped hadith JSON is not usable.
- Hisnul Muslim translations are published books. No redistribution grant was found.

## Baseline CI before this audit

Head `3afb865` completed successfully:

https://github.com/aabidbhat42/MyLove-v1/actions/runs/52596221246

That run is the code baseline. This documentation commit must get its own green run before the audit is called verified. The result is recorded below after that run finishes.

## Audit CI

Documentation commit `a26dc90a00a4411ca6995708dc7b030ec1b7fd55` passed debug APK, unit tests, and lint:

https://github.com/aabidbhat42/MyLove-v1/actions/runs/52597879053

No product code changed in that commit, so this is a baseline rerun rather than a feature test.

## Unresolved questions

- Will the app be commercial? Needed before any Tanzil translation or reciter is reconsidered.
- Which English Quran edition should be licensed?
- Should a sunnah.com API key be requested, accepting that a full offline hadith copy is not currently offered?
- Which reciter, if any, is worth a licence request?
- Confirm the Tanzil file version and checksum when, and only when, the asset is added.

## Not started

Quran reader, hadith, duas, notifications, and companion retrieval.
