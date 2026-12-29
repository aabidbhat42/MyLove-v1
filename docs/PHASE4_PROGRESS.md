# Phase 4 progress

**Status: audit only. Not implemented.**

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

Quran reader, hadith, duas, tasbih, prayer times, notifications, and companion retrieval.
