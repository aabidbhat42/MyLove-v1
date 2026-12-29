# Phase 4 — Islamic content and prayer experience

**Status: specification only. Nothing in this phase is implemented.**

Checked against `rebuild/mylove-v1` at `3afb865` on 30 December 2026 (IST).

## Purpose

Add a private, local-first Islamic section to the existing Islam tab. The section must stay separate from the companion model. The model must not invent a verse, hadith, dua, or ruling.

This is a Sunni-oriented reading and prayer aid. It is not a fatwa service. Where Sunni schools differ on a calculation, the app shows the selected method. It does not declare one school universally correct.

## What the app already does

- The Islam destination exists and shows a “Coming soon” card. It does not load any religious text.
- `IntentRouter` blocks prompts that mention Quran, Hadith, ayah, surah, fatwa, or ruling. The block text says religious content must come from verified sources.
- Room is version 2. Existing tables are cycle, mood, symptom, sleep, memory, special date, and companion transcript. None of them store Islamic content.
- There is no `assets/` directory, no location permission, and no prayer or audio dependency.

## Product areas

### Quran

- Complete Arabic text of the Hafs narration, shown verbatim.
- Surah list, surah view, and ayah view.
- Search by surah name, surah number, ayah number, and text.
- Bookmarks and a single reading position, stored on the device.
- Optional audio later, only for a reciter whose licence allows it.
- Reading must work with no network once the Arabic text is on the device.

An English translation is required before the Quran section is called complete, but only a named edition whose redistribution terms have been checked. Until then the reader shows Arabic and says the translation is not available. It must not substitute a scraped translation.

### Hadith

- Show a narration only with its collection, book, and hadith number.
- Store the grade exactly as supplied, including the scholar who graded it.
- Present Sahih, Hasan, Da'if, and other grades as labels from that source. Do not collapse them into an app-invented grade.
- Sahih al-Bukhari and Sahih Muslim may be identified as those collections. That label is not a new grading.
- Never paraphrase a narration and present the paraphrase as the text.
- Never invent a reference.
- A full collection is out of scope until a dataset or API explicitly allows the storage this app needs.

### Duas and adhkar

- Morning and evening adhkar, daily duas, and occasion lists.
- Each item needs Arabic, a transliteration, a translation, a source reference, and any authenticity note that came with that source.
- Categories and bookmarks.
- Do not copy Fortress of the Muslim / Hisnul Muslim, or any other compiled book, until that edition’s publisher grants redistribution. Quranic duas may later be quoted from the bundled Quran text, with the surah and ayah.

### Tasbih

- A counter with increment, decrement, and reset.
- The user can name the dhikr and set a target count.
- Counts persist on the device.
- Built-in short phrases, if any, are labels for the counter. They are not presented as a sourced narration unless a cleared source is attached.

### Prayer times

- Calculate times on the device from coordinates, date, calculation method, and Asr madhhab.
- Methods to expose, matching Adhan: Muslim World League, Egyptian, Karachi, Umm al-Qura, Dubai, Qatar, Kuwait, Moonsighting Committee, Singapore, North America, and Turkey.
- Asr: Shafi (earlier) or Hanafi (later). This is the shadow-length difference used by the library. It is not a ruling that one is obligatory for every user.
- The user can enter latitude and longitude manually.
- Location permission is optional. If it is denied or the fix is unavailable, the screen asks for a manual location and does not invent a city.
- The screen names the method and states that the times are astronomical calculations for that method, not a universal authority. High latitudes can make a method fail or need a published fallback; that limitation must be visible.

## Privacy

- No account is required for reading, counting, or calculating times.
- Bookmarks, progress, tasbih counts, and prayer settings stay in Room or DataStore.
- Location, if the user allows it, is used to calculate times. It is not sent to the companion model.
- Audio cache, if added later, stays in app-private storage and can be removed.

## AI boundary

The companion remains blocked from religious generation until a retrieval tool exists. That tool may return only rows stored from a cleared source, including the source metadata. It may not complete a missing reference, summarise a hadith as if it were the wording, or answer a request for a fatwa. If no stored row matches, the answer is that the app does not have a verified source for that question.

## Out of scope for the first implementation

- Bundling or downloading Quran, Hadith, or dua text before the licence check in `PHASE4_DATA_SOURCE_AUDIT.md` is accepted.
- Changing Cycle, Companion, or Memories behaviour.
- A new database version in the audit commit.
- Notifications and the home dashboard. Those belong to the later roadmap phase for home, sleep, and notifications. Prayer times can be calculated before notifications exist.

## Done means

A feature is done only when the text or calculation is on the device, the screen can show it, errors and missing permissions are handled, source metadata is visible, tests cover the calculation or the query, and this set of documents is updated. A placeholder card is not done.
