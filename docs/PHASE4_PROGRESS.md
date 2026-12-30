# Phase 4 progress

**Status: prayer times, Tasbih, the Quran reader, ClearQuran English text and audio, the HadeethEnc Hadith library, and a small duas section are implemented. Arabic recitation is not.**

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

## Quran reader

- The Islam tab now has Prayer, Quran, and Tasbih. Prayer times and Tasbih behaviour are unchanged.
- Arabic text: Tanzil Uthmani, version 1.1, published February 2021. Downloaded 30 December 2026 from the official Tanzil download with pause marks, sajdah signs, and tatweel. Rub signs and me_quran sequential tanween were not requested.
- File SHA-256: `6933e133dd56db778c801bf738848454e43648105a151e8d84d86a7cae39ec5f`.
- Metadata: Tanzil `quran-data.xml` version 1.0. SHA-256 `8867c1d88191472adec9db694b3cd9f135b1a2ef580574d32cf888dcb22c5c7a`. It supplies surah names and the juz and hizb-quarter boundaries.
- Licence: Creative Commons Attribution 3.0. The original copyright notice remains in the bundled file and is shown in the reader. The app links to https://tanzil.net/. The Arabic lines are not edited, translated, or generated.
- Checked before bundling: 114 surahs, 6,236 ayahs, no missing or duplicate identifiers, and every surah length matches the metadata. Al-Fatiha 1, Al-Baqarah 1, At-Tawbah 1, and An-Nas 6 match the file exactly.
- The reader lists surahs, opens them right to left in Scheherazade New, numbers ayahs, moves to the previous or next surah, jumps to an ayah, searches names and Arabic text, and keeps bookmarks and a last-read place.
- Room is version 4. `MIGRATION_3_4` adds `quran_bookmark` and `quran_progress` only. Quran text stays in the asset, not in a second table. Other tables are not changed.

Debug APK, unit tests, and lint passed on `0b052862ed38a8fe2f31aa56d37067770e3649a4`: https://github.com/aabidbhat42/MyLove-v1/actions/runs/52610703500

## English translation

- One translation only: ClearQuran, Allah Edition, by Talal Itani.
- Source: https://clearquran.com/download/ and the plain-text file https://d.clearquran.com/text/clearquran-txt-allah-edition.zip
- File date: 9 October 2026. Downloaded 30 December 2026. SHA-256 `138b00041d6013f2dd96e84038529044da53748e8c534942af37edd2a4ca3eb5`.
- Licence: CC BY-ND 4.0. The translator also allows commercial use and format conversion. The words must not be changed, added, or removed. Credit: “Translation by Talal Itani, ClearQuran.com”.
- Saheeh International was not bundled. Tanzil’s translation terms are non-commercial and do not grant redistribution. A separate publisher grant for an offline commercial app was not verified.
- The file has 6,236 lines and the same surah and ayah numbers as the Tanzil Arabic text. The Arabic file was not edited. English is stored separately.
- Tanzil prefixes the basmala to ayah 1 of most surahs. This translation numbers the basmala only as 1:1, so 2:1 remains “Alif, Lam, Meem.” Neither text was changed to hide that difference.
- The reader can show Arabic only, which is the default, or Arabic with the English line under it. Search can use the English wording. Bookmarks and the last-read place are unchanged. No database migration was required.

Debug APK, unit tests, and lint passed on `b64d14e667ceaa81462c81853416a40074b10d1c`: https://github.com/aabidbhat42/MyLove-v1/actions/runs/52673515756

## Quran audio

- Arabic recitation is not included. EveryAyah and the Islamic Network do not grant an explicit licence, and the reciter keeps the copyright.
- English ayah audio is Talal Itani’s ClearQuran, Allah Edition, verse-by-verse MP3 zip. The same CC BY-ND 4.0 terms as the text apply: words unchanged, credit required. The zip is not inside the app. It is about 269 MB, last modified 16 April 2026, at `https://d.clearquran.com/quran-in-english-clearquran-mp3-verse-by-verse-edtion-allah.zip`.
- A bundled index maps all 6,236 ayahs to a byte range in that zip. Playback downloads one ayah, checks the range, decodes it, and caches the MP3. Play, pause, resume, seek, next, previous, and repeat-ayah are available. Playback continues in a media foreground service.
- Files named `surah-000` are not treated as ayahs because the publisher did not number them as ayahs.
- This needs a network connection the first time an ayah is played. It is not Arabic tajweed recitation.

Debug APK, unit tests, and lint passed on `b743f56`: https://github.com/aabidbhat42/MyLove-v1/actions/runs/52679222127

## Hadith

- Source: HadeethEnc English and Arabic SQLite editions, downloaded unchanged on 30 December 2026.
- Terms, from https://hadeethenc.com/en/api-docs: the wording must stay intact, HadeethEnc.com must be credited, and translations must not be placed behind a paywall. Offline storage in an app is allowed.
- English file SHA-256 `20e794ba8a0549dee3e08f3ab96dcd80b467e681ab165839faee3b30dfd9cabb`. Arabic file SHA-256 `0eaec8283524c4d2bf9fb8cf1d0c0a77c753d472ac962cb51413a2c3cd8da70a`.
- 2,328 entries have English and Arabic. 1,254 further entries are Arabic only. No English was written for them.
- Grades and source lines are copied as HadeethEnc worded them. The app does not turn those grades into a claim that every scholar agrees.
- The files do not give a separate book number and Hadith number for every entry, so the app does not invent them. Reference notes are shown when the Arabic edition includes them.
- Two entries have different Arabic in the two editions. The screen keeps the Arabic that was packaged with the English translation and says so.
- Saved Hadiths use a new `hadith_bookmark` table. The database migration is 4 to 5 and does not change other tables.
- Sunnah.com was not used.

Debug APK, unit tests, and lint passed on `38936cfe006bc1cf36666cbc59fbb7baf3ed9d05`: https://github.com/aabidbhat42/MyLove-v1/actions/runs/52681602277

## Duas and adhkar

- A short Duas section is in the Islam tab. It is not a copy of Hisn al-Muslim.
- Fifteen Quranic duas are ayah references. Arabic comes from the bundled Tanzil text and English from ClearQuran. The words are not rewritten. There is no separate transliteration, because no licensed transliteration was found.
- Twelve Hadith duas are existing HadeethEnc entries: 5490 and 5485 for morning and evening, 3008 for evening, 6034 and 6167 for sleep, 6003 for travel, 5503 and 5482 for daily use, 5507 and 5402 for dhikr, and 3518 and 3096 for prayer. Grades and source lines stay in HadeethEnc's wording.
- Saved duas use `dua_bookmark`. Migration 5 to 6 adds only that table.
- Copy sends the Arabic, English, and reference to the clipboard. No audio and no reminders were added.

Debug APK, unit tests, and lint passed on `136aae234c359cf825d59d290a956ccdac4272fd`: https://github.com/aabidbhat42/MyLove-v1/actions/runs/52682900707

## Still not implemented

- Arabic Quran recitation. No explicit reciter licence was found.
- A licensed transliteration of the duas.
- Hisn al-Muslim or any other adhkar book whose redistribution terms were not established.
- A second English Quran translation.
- Prayer notifications.
- Companion retrieval of religious sources. The companion still refuses to generate Quran, Hadith, or rulings.

## Limitations

- No notification or home countdown yet
- Device location uses the last known fix only. There is no continuous tracking and no Play Services dependency
- A phone timezone that does not match the entered coordinates will show times in the phone timezone
- High latitudes can fail for a method on some dates. The screen says so instead of inventing a time
- Calculation was checked against Adhan’s published fixture, not against a local mosque

Debug APK, unit tests, and lint passed on `4fc9dba6907748e3f2125894c8d580daf1bff8bc`: https://github.com/aabidbhat42/MyLove-v1/actions/runs/52601474648


## Original audit snapshot

This snapshot is how the repository looked before Phase 4 was built. It is not the current state.

- `IslamScreen` was a coming-soon card.
- There was no `app/src/main/assets` directory.
- Room was version 2.
- DataStore held onboarding and AI consent only.

## Phase 4 closure

Checked against the code on `136aae234c359cf825d59d290a956ccdac4272fd`. This was a source and CI audit, not a phone test.

| Area | Result |
| --- | --- |
| Prayer times | Implemented. Adhan 0.0.5. Unit tests for the published fixture, Hanafi and Shafi'i Asr, and missing location. |
| Tasbih | Implemented. Room migration 2 to 3. Unit tests for the counter rules, persistence, and migration. |
| Arabic Quran | Tanzil Uthmani, 114 surahs and 6,236 ayahs, unchanged. |
| English Quran | Talal Itani, ClearQuran, Allah edition, CC BY-ND 4.0. |
| Quran audio | ClearQuran English ayah audio. The zip is not in the app. Arabic recitation is not included. |
| Hadith | HadeethEnc English and Arabic SQLite files, unchanged. Migration 4 to 5 adds bookmarks only. |
| Duas | 15 Quranic passages and 12 HadeethEnc entries. Migration 5 to 6 adds bookmarks only. |
| Database | Versions 1 through 6 have explicit migrations. Destructive migration is off. |
| Privacy | Records stay in Room. AI consent still defaults off. The Hugging Face token stays in the Android Keystore. No analytics SDK was added. |
| CI | The duas commit passed its debug build, unit tests, and lint. Earlier Phase 4 commits have their own green runs recorded above. |
| Device | Not tested on a phone or emulator. |
| Licensing | Tanzil, ClearQuran, and HadeethEnc are documented. Arabic recitation and Hisn al-Muslim remain blocked. |

The companion blocks religious generation in `IntentRouter`: "Religious content must come from verified sources. The AI will not invent Quranic verses, Hadith, or rulings." That check was not weakened.

### Still needs a device

- Arabic font and long Quran scrolling
- English audio download, headphones, and the media notification
- First copy of the Hadith database
- Vibration, coarse location, and notification permission
- The Islam section on a narrow screen
- `AndroidManifest.xml` has no location permission and `android:allowBackup="false"`.
- Dependencies do not include a prayer library, a media player, or an Islamic SDK.
- The companion blocks religious prompts and is not a retrieval system.
- The legacy MyLoveApp2 note in `docs/PHASE0_LEGACY_ASSESSMENT.md` is historical. Those files are not in this repo and are not cleared for copying.

## Recommended sources

- Arabic Quran: Tanzil Uthmani 1.1 is now bundled. See the Quran reader section.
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

Arabic recitation, further translations, and companion retrieval.
