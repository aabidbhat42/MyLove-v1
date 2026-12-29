# Phase 4 — Data source audit

Checked 30 December 2026 (IST). No dataset was downloaded and none is bundled.

The repository has no Quran text, translation, hadith, dua file, recitation, or prayer-time library. `docs/PHASE0_LEGACY_ASSESSMENT.md` says the older MyLoveApp2 project had partial Quran and prayer work. That code is not in this repository and is not approved for reuse until its files and licences are identified separately.

## Recommendation

| Need | Recommendation | Why |
| --- | --- | --- |
| Arabic Quran | Bundle Tanzil Uthmani (Hafs), verbatim, with the Tanzil notice and a link to tanzil.net | Written licence for copying into an application, offline, no API key |
| English translation | Do not bundle yet | Tanzil’s translation terms are non-commercial and restrict redistribution. Other popular translations are copyrighted editions |
| Audio | Do not bundle. Optional later streaming only after a named reciter’s terms are accepted | Recitations stay with the reciter. Several hosts forbid treating the files as an owned dataset |
| Hadith corpus | Do not bundle scraped JSON. Do not mass-copy sunnah.com | sunnah.com forbids scraping and mass reproduction. Its offline dump is not available. API use needs a key and still does not grant a private full copy |
| Duas / adhkar | Do not bundle Hisnul Muslim or similar books | Published translations are copyrighted. Quote Quranic duas later from the Tanzil text only |
| Tasbih | No external text required | Counter and user-entered labels |
| Prayer times | `com.batoulapps.adhan:adhan2` from batoulapps/adhan-kotlin, MIT | On-device calculation, Hanafi and Shafi Asr, manual coordinates, no network |

Bundle only the Arabic Quran at first. Download extra text only after a specific licence allows storing it, and only with the user’s consent. Prayer settings and tasbih counts are the user’s own data and belong in DataStore or Room.

## Sources

### Tanzil Quran text

- Provider: Tanzil Project. Page: https://tanzil.net/docs/text_license
- Dataset: Tanzil Quran text. The project describes it as a monitored copy derived from the Madinah mushaf, Hafs narration. The exact file version must be read from the file header at the moment it is added. This audit did not download the file.
- Completeness: intended to be the full Quran. The implementation must count 114 surahs and 6,236 ayahs before release. That count was not run here.
- Languages: Arabic. Tanzil also publishes a simple text. Display the Uthmani text. A second Tanzil edition may be used only as a search index, and only if that file carries the same verbatim licence. The index must not replace the displayed text.
- Attribution: name Tanzil Project, include the copyright notice, and link to tanzil.net so users can follow updates. https://tanzil.net/updates/
- Licence: Creative Commons Attribution 3.0, plus Tanzil’s own terms. Copyright line on the page: 2007–2021 Tanzil Project. The site footer also says 2007–2026.
- Redistribution: verbatim copies may be copied and distributed. Changing the text is not allowed. Use in an application is allowed with the attribution and the link.
- Offline: yes. A bundled asset is the point of the licence.
- API limits: none. This is a file, not an API.
- Risk: a later Tanzil correction will not reach installed apps until the asset is updated. The in-app notice should point at tanzil.net/updates/. Do not “clean up” orthography.

### Tanzil translations

- Provider: Tanzil. Page: https://tanzil.net/trans/
- Dataset: the translation list hosted there, including widely used English editions.
- Completeness: many languages. Not reviewed verse by verse.
- Languages: multiple. English editions are present, but each translator’s own rights still apply.
- Attribution: Tanzil asks for a link back to that page when more than three of the listed translations are used.
- Licence: the page says the translations are for non-commercial purposes only. Other use needs permission from the translator or publisher. Redistributing that list on another site is not allowed without Tanzil’s permission. The CC BY notice on the Arabic text does not cover translations.
- Offline: not approved. A bundled translation would be redistribution.
- API limits: not an API.
- Risk: Saheeh International, Clear Quran, and revised Yusuf Ali editions are copyrighted translations even when a file appears in a public dump. `risan/quran-json` has warned that its older tree shipped Saheeh International under the wrong licence. Do not use that dump.

### Quran Foundation / Quran.com API

- Provider: Quran Foundation. Terms: https://api-docs.quran.foundation/legal/developer-terms/ (page stated last updated 20 November 2026). Content API host documented at https://api-docs.quran.foundation/
- Dataset: Quran text, translations, and related content behind OAuth client credentials.
- Completeness: the production content API is documented as the full 114-surah set.
- Languages: several translations. The exact edition list was not copied into this repo.
- Attribution: developer terms require the text to be shown unaltered and credit where the terms require it.
- Licence: a revocable, non-transferable API licence. Content may be displayed inside an app. Selling, sublicensing, or redistributing the content or raw API data as a dataset is not permitted. Charging, ads, or donations can be allowed. That is not permission to ship the JSON in git.
- Offline: their content-sync guidance says supported offline resources sync at least every seven days when the network exists. That is a cache, not a permanent private bundle.
- API limits: OAuth credentials, a backend-style client, and ongoing compliance. This app has no server. Embedding a client secret in the APK is not acceptable.
- Risk: access can be revoked. The legacy unauthenticated `api.quran.com` host is documented as deprecated.

### Al Quran Cloud

- Provider: Islamic Network. Terms: https://alquran.cloud/terms-and-conditions (page stated last updated 13 November 2026).
- Dataset: REST API for Arabic editions, translations, tafsir, and recitation URLs. Audio is on `cdn.islamic.network`.
- Completeness: several Arabic editions and many translations. Not independently verified here.
- Languages: many.
- Attribution: credit the text source on republication. Credit a translator by name. Sources are listed on their credits page.
- Licence: the terms say the services are offered as is, without warranty, and that they do not give express permission for any specific use case. They also say the Quran text may be used, stored, and shown if it is unchanged, with credit when republished. Translations and recitations remain the copyright of the translators and reciters.
- Offline: text storage is described as allowed. Audio may be streamed, embedded, and downloaded for personal and educational use. They ask clients to cache audio. A commercial product may be asked to remove a reciter.
- API limits: no key. A soft per-IP limit is reported by third-party checks. Do not depend on an undocumented rate for offline reading.
- Risk: two Arabic texts (Tanzil bundled and Al Quran Cloud cached) could diverge. If Tanzil is the display source, do not also store a second Arabic edition. Audio remains a later, separate decision.

### fawazahmed0/quran-api

- Provider: a community CDN. The repository code is published under the Unlicense. Translations are not covered by that Unlicense.
- Not recommended. The packaging licence does not clear the English text.

### sunnah.com

- Provider: Sunnah.com. About: https://sunnah.com/about . Developers: https://sunnah.com/developers . API description: https://sunnah.stoplight.io/docs/api/
- Dataset: hadith collections with Arabic and English, and grades where they have entered them. Arabic is described as coming from al-eman.com and older sources. English uses named translators. Grades shown include Shaykh al-Albani and Darussalam (Hafiz Zubair Ali Za'i). They say further graders are not entered yet.
- Completeness: not a finished graded corpus. The API page says it exposes a portion of the data after manual checks.
- Languages: Arabic and English.
- Attribution: keep collection, book, number, and grader with every row.
- Licence: no general copyright grant was found. The about page forbids scraping and mass reproduction of entire books or collections. Reproducing an individual hadith, or a selection, for teaching is permitted. The API is the supported way to fetch data. An offline dump is marked “not available yet”. A key is required and is requested through a GitHub issue.
- Offline: not granted for a full private bundle.
- API limits: API key, partial data, no published permission to mirror the corpus.
- Risk: GitHub projects such as `AhmedBaset/hadith-json` are scraped from sunnah.com. The maintainer has said they do not have permission to publish the hadiths. Do not vendor those files.

### Hisnul Muslim and other dua books

- Provider: compiled by Sa'id bin Ali bin Wahf al-Qahtani. English editions are sold by publishers including Darussalam.
- Dataset: not present in this repo.
- Completeness: the printed English editions are a curated book, not a public-domain dump.
- Languages: Arabic plus publisher translations and transliterations.
- Attribution: would have to name the compiler, translator, and publisher.
- Licence: no redistribution grant was found. A bookstore page is not a licence.
- Offline: do not bundle.
- Risk: copying Arabic-plus-translation rows from a PDF or website would be a copyright breach even if each dua also exists in the Quran or Sunnah.

### Adhan Kotlin

- Provider: Batoul Apps. Repository: https://github.com/batoulapps/adhan-kotlin . Licence file: MIT, copyright 2016 Batoul Apps.
- Library: `com.batoulapps.adhan:adhan2:0.0.7` as written in the README on the day of this audit. Re-read that coordinate before adding the dependency.
- Completeness: calculation only. Methods in the README: Muslim World League, Egyptian, Karachi, Umm al-Qura, Dubai, Qatar, Kuwait, Moonsighting Committee, Singapore, North America, Turkey, and Other. Madhhab values: Shafi and Hanafi.
- Languages: not a text source.
- Attribution: keep the MIT notice with the dependency.
- Licence: MIT. Commercial use and shipping the library are allowed. No religious text is included.
- Offline: yes. Calculations use coordinates and date. They do not call a server.
- API limits: none.
- Risk: the library’s own notice says the software is provided as is. The app must say the result is a calculation for the selected method. Jean Meeus’s astronomical formulae are the library’s stated basis. That is not a claim that a local mosque uses the same method.

### Aladhan and similar prayer HTTP APIs

Not recommended. A network timetable adds a dependency, a privacy question for the coordinates, and no benefit over the MIT library. If a user wants to compare a result with a local mosque, that stays a manual adjustment, not a silent API call.

## What may be bundled later

1. Tanzil Arabic, after the chosen file’s header is checked and the notice is kept beside the asset.
2. Nothing else, until the matching row above changes.

## What may be downloaded only with consent

- A translation or recitation whose owner allows storage in an app, cached in private storage, with the owner named on screen, and with a way to delete the cache.
- Hadith rows only if sunnah.com, or another rights holder, grants that storage in writing or through API terms that clearly allow it.

## Unresolved

- Whether this app will be sold, carry ads, or take donations. That matters for Tanzil translations and for some reciters. It does not block the CC BY Arabic text if the notice is kept.
- Which single English Quran edition the product should license.
- Whether to request a sunnah.com API key, knowing a full offline hadith library is still not offered.
- Which reciter, if any, will be approached for audio.
- The exact Tanzil file version and checksum, to be recorded when the file is actually added.
