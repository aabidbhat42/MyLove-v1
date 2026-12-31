# Phase 8 progress

**Status: AUTOMATED CHECKS PASSED — DEVICE VERIFICATION PENDING. Not release-ready. Not published.**

Phase 7 was not closed. No phone results were supplied. The audit commit is `3559d5d259247d17943b5c7ca80d2e4b84d2636a`. Debug build, unit tests, unsigned release build, and both artifact uploads passed on `3559d5d259247d17943b5c7ca80d2e4b84d2636a`: https://github.com/aabidbhat42/MyLove-v1/actions/runs/52710079865. The documentation commit `abc8c46` then failed in https://github.com/aabidbhat42/MyLove-v1/actions/runs/52711778671 because `:app:collectReleaseDependencies` ran out of Java heap. That is a build-memory failure, not a test failure. The Gradle heap is now 4 GB and the release APK is built in a fresh process. The lint step can still look green when lint fails, because the workflow ends that command with `|| true`.

Commit `b563fad` removed that `|| true`. Commit `6fc4d5a` then passed debug, unit tests, lint, and unsigned release on https://github.com/aabidbhat42/MyLove-v1/actions/runs/52742779319. That run's `app-release-unsigned.apk` is `SIGNED=no`, SHA-256 `12c704158e5d7ac1a41a8548de0e43545a5208368e0bb0120583465705421d7c`. Phase 7 and Phase 8 remain open. Phone checks remain undone.

Release file from the heap-fix run https://github.com/aabidbhat42/MyLove-v1/actions/runs/52713249630 : `app-release-unsigned.apk`, `SIGNED=no`, SHA-256 `ebff738d4ad73f8e4ccd360ba0927174b8f17be81cf9cba321da67e8e861cd7b`. The artifact zip is about 102 MB. An earlier successful unsigned APK, run 52710079865, had SHA-256 `909115b3a3470c846f5ed7bba3ffbd6dc2401ae13d506cb823f0e9dcb6ac1f09`. The bytes differ because the package stores build timestamps. Use the `sha256sum` line from the run you download. It is not a signed release and not a Play upload. Phone testing should use `app-debug` from that same run.

## What was inspected

Branch `rebuild/mylove-v1` at the Phase 7 documentation tip `b2e11fce0d1e53bcc5bb58f0da47ddf3176bc248`, then the release-audit commit that adds this file.

Reviewed: manifest, Gradle, navigation, Room version 8 and migrations 1→8, DataStore consent, companion routing, prayer location, photo import, audio service, CI, and the licence notes already in `docs/PHASE4_PROGRESS.md` against the files in `app/src/main/assets`. Room, consent, religious text, and photo bytes were not changed.

There is no Android SDK in the writing environment. Unit tests were not re-run locally. GitHub Actions is the check. There are no instrumentation tests and no emulator step in CI, so navigation, TalkBack, rotation, and real permission prompts are not automated.

## Feature inventory

Classification is from code and unit tests, not from a phone.

| Area | Automated | Needs a phone | Partial or blocked |
|---|---|---|---|
| Home cards and shortcuts | Summary rules have unit tests | Empty data, hidden cards, denied permission | |
| Cycle engine, calendar, estimates | Engine and calendar tests | Logging, edit, delete, month and leap-year use | Fertile window must stay labelled as an estimate. Not medical advice. |
| Prayer times | Calculator and preference tests | Location denial, timezone, reminder on and off | Times are estimates, not a mosque timetable. |
| Tasbih | Rules, repository, preference tests | Vibration, restart, one-handed use | |
| Quran text | 114 surahs and 6,236 ayahs asserted in tests | RTL, bookmarks, last read, search on a phone | |
| English Quran audio | Index and player tests exist | Foreground notification, interruption, cache | Arabic recitation is not included. The zip is downloaded, not bundled. |
| Hadith and duas | Asset, library, and catalog tests | Offline screens versus companion answers | No invented grades. No Hisn al-Muslim. |
| Memories | Import rules and migration SQL | Picker, albums, deletion, reminders | Imported files can still contain EXIF. See below. |
| Sleep and reminders | Sleep rules and schedule tests | Permission denial, quiet hours, reboot | WorkManager is inexact. No exact-alarm permission. |
| Companion | Consent, retrieval, streaming mocks | Token, live network, stop, dark mode, large text | Phase 7 checklist is the required phone pass. |
| Settings | Consent defaults tested | Token field, switches | Profile and backup sections still say "coming soon". |

## Database

- Room version is 8. `DatabaseModule` registers migrations 1→2 through 7→8. There is no `fallbackToDestructiveMigration`.
- Migration tests replay each step's SQL on an in-memory SQLite database and check that the step does not drop unrelated tables. They are not Android Room `MigrationTestHelper` tests, and they do not walk one database from version 1 to version 8 with a realistic mix of rows.
- Schema export is configured (`room.schemaLocation`) but no schema JSON is committed under `app/schemas`.
- DataStore holds consent, prayer, tasbih, and care preferences. Those are not in Room. An upgrade test on an installed app has not been done.

## Security and privacy findings

Kept as they are, because the code already matches the intended rule:

- `android:allowBackup="false"`. No backup-rules XML. No cloud sync.
- Launcher activity is the only exported component. The audio service and the time-change receiver are not exported.
- Audio notification `PendingIntent`s use `FLAG_IMMUTABLE`.
- Permissions: coarse location, vibrate, internet, notifications, and media-playback foreground service. No fine location, no photo-library permission (the system picker is used), no analytics SDK, no ad SDK.
- Location is requested only from the prayer screen when the user chooses device location. Manual coordinates remain available.
- The Hugging Face token is encrypted with the Android Keystore. It is not in source. A restore onto a new device can fail to decrypt it. The store clears an unreadable value instead of crashing. That path is unit-tested with a fake cipher, not on a phone.
- Consent defaults are off. Personal facts are not attached to religious lookups.

Open findings, not fixed in this pass:

1. Photo import copies the original bytes. JPEG, PNG, and WebP can keep EXIF, including GPS. The files stay in app-private storage and backup is off, so they are not in Android Auto Backup, but the location is still inside the file. Stripping it by re-encoding was not done here, because that can change the picture and there is no phone check yet.
2. Lint runs in CI and then `|| true`, so a lint failure does not fail the workflow. The lint step can look green either way.
3. `applicationId` is still `com.example.myloveapp`. That is fine for this private debug app. It is not a finished Play identity. It was not changed, because changing it orphans existing installs.
4. `targetSdk` is 35. Google's Play page, checked 30 December 2026, says that since 31 August 2026 a new phone app or an update must target Android 16 (API 36). The extension date of 1 November 2026 has passed. https://developer.android.com/google/play/requirements/target-sdk — Target was not raised in this pass. API 36 behaviour was not tested on a device.
5. Release minify is off. No R8 shrink test.
6. Settings still shows "coming soon" for profile and for encrypted backup / export / delete. Those were not promised as finished.

## Religious content and licences

Checked against the files and `docs/PHASE4_PROGRESS.md`. The words were not edited.

| Material | What is in the app | Licence as recorded | Release note |
|---|---|---|---|
| Arabic Quran | `quran-uthmani.txt`, Tanzil Uthmani 1.1. Notice is at the end of the file. Copyright 2007–2026 Tanzil Project. | CC BY 3.0. Verbatim copy. Changing it is not allowed. Credit Tanzil and link to tanzil.net. | Permitted if the notice stays. |
| Quran metadata | `quran-data.xml`, copyright 2008–2009 Tanzil.info, `license="cc-by"`. | Same attribution family. | Keep the file unchanged. |
| Arabic font | Scheherazade New, SIL OFL in `ScheherazadeNew-OFL.txt`. | OFL. | Allowed. Do not sell the font alone. |
| English Quran | `clearquran-allah-edition.txt`, Talal Itani, Allah edition. | CC BY-ND 4.0. Words must not be changed. Commercial use is allowed by the translator's note in Phase 4. Credit "Translation by Talal Itani, ClearQuran.com". | Do not revise the wording. |
| English audio | Not bundled. Index file plus download from `d.clearquran.com`. | Same CC BY-ND 4.0 terms, per Phase 4. | Confirm the zip is still the Allah edition before a public release. Arabic recitation is a blocker if someone expects it. It is intentionally absent. |
| Hadith | `hadith/en.sqlite` and `ar.sqlite`. | HadeethEnc terms recorded in Phase 4: wording intact, credit HadeethEnc.com, translations not behind a paywall. | Not re-downloaded in this pass. Grades stay as supplied. |
| Duas | 15 Tanzil/ClearQuran passages and 12 HadeethEnc ids. No separate transliteration. | Covered by those two sources. | Do not add Hisn al-Muslim. |
| Prayer math | `com.batoulapps.adhan:adhan2-jvm:0.0.5`. | MIT, Batoul Apps. | Calculation, not a mosque timetable. |

## Release build

`assembleRelease` is in CI, with `signingConfig = null`. Run 52713249630 printed `SIGNED=no` and SHA-256 `ebff738d4ad73f8e4ccd360ba0927174b8f17be81cf9cba321da67e8e861cd7b` for `app-release-unsigned.apk`. Run 52710079865 printed `909115b3a3470c846f5ed7bba3ffbd6dc2401ae13d506cb823f0e9dcb6ac1f09`. No keystore, password, or token was added.

Signing, when you choose to do it, stays outside chat:

1. Create a keystore on a machine you control. Do not commit it.
2. Release signing still does not read a keystore. Debug CI signing is separate: `docs/CI_DEBUG_SIGNING.md`. The workflow now requires those debug secrets and does not fall back to the runner debug key.
3. Do not reuse the debug key from GitHub-hosted runners. Those keys changed between jobs and were not kept.

Play is not configured. Nothing was published.

## Tests

38 unit-test classes. They cover cycle math, prayer math, tasbih, Quran counts, translation mapping, hadith assets, duas, memory rules, sleep rules, schedule rules, consent, retrieval, and streaming with a fake transport. They do not call Hugging Face.

Not run here: instrumented UI tests, a full Room upgrade on a populated database, photo EXIF, audio focus, or any phone checklist.

## Still required before calling Phase 8 complete

1. Phase 7 phone results, recorded against `docs/PHASE7_DEVICE_TEST_CHECKLIST.md`.
2. The Phase 8 phone list in `docs/PHASE8_DEVICE_TEST_CHECKLIST.md`.
3. A decision on EXIF stripping, tested on a real photo.
4. A decision on `targetSdk` 36 and on the final application id, only if you want Play.
5. A real lint gate, after the current lint report is read.
6. Your approval before any store upload.
