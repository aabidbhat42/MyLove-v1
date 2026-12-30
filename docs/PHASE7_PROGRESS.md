# Phase 7 progress

**Status: IMPLEMENTED — AUTOMATED CHECKS PASSED — DEVICE VERIFICATION PENDING.**

Debug APK, unit tests, and lint passed on `d90b80dd05215f0f608a2a68c45e3f38a728813a`: https://github.com/aabidbhat42/MyLove-v1/actions/runs/52702437188. That run uploads the `app-debug` artifact. The phone checks in `docs/PHASE7_DEVICE_TEST_CHECKLIST.md` have not been done.

## What was already there

- One Hugging Face provider, `meta-llama/Llama-3.2-3B-Instruct`, at `https://router.huggingface.co/v1/chat/completions`.
- Consent flags for remote AI, cycle, mood, sleep, and memory. All default off. The token stays in Android Keystore.
- The model request was the current user message only. Saved turns were not replayed.
- Cycle status came from `CycleEngine`. Symptom logging waited for confirmation.
- Religious generation was blocked. Quran, Hadith, and dua screens already read the bundled files.
- English-only checks ran before any network call. Streaming, stop, and clear-conversation already existed.

## What this phase adds

- A question is routed before any personal records are read. "Help me organise my day" attaches nothing. Sleep, mood, memory, and cycle words select only those categories.
- Cycle-only questions still stay on the phone. The model is not asked to predict a period. If the question also needs another category, it can go to the model only when every needed category is allowed.
- Facts are at most three recent rows. Sleep notes, mood notes, memory photos, locations, and the fertile window are not included. A memory caption is included only when the question asks what was written and memory sharing is on.
- Consent is read again immediately before the facts are loaded, again after they are loaded, and again inside the provider call. If it is off at any of those points, the request stops and the facts are not sent. A change after the network call has already started cannot pull those bytes back.
- If one needed category is off, the whole request is refused. A partial personal prompt is not sent.
- The transcript stores the answer and, when context was used, the line "Allowed context was included" plus the category names. It does not store the facts.
- Direct Quran, Hadith, and dua questions are answered from the files on the phone. The model is not called. Explanations, tafsir, fatwas, and madhhab rulings, including Hanafi, are refused. The reply tells the user to ask a qualified scholar.
- Search is exact. A surah and ayah such as `2:255` or "surah 2 ayah 255" returns that stored line. A surah name or number alone names the surah and does not dump it. Other words use a contains search and show at most three hits, labelled as search matches. Missing text stays missing.
- The Companion screen can copy a reply. Retry is offered after an error, a stop, or a missing model, and it does not add a second copy of the same user line. Stop was already there.
- No connection, a rejected token, and rate limiting have distinct messages. A failed request is not retried by itself. Retry checks consent again.
- Settings can turn off cycle, mood, sleep, and memory sharing in one step. Remote AI remains its own switch. Each category still explains that the text goes to the hosted model and can be turned off.

## Sources

- Arabic Quran: Tanzil Uthmani, unchanged. Credit stays with the Tanzil Project.
- English Quran: Talal Itani, ClearQuran, Allah edition, CC BY-ND 4.0. The words are not edited.
- Hadith: HadeethEnc English and Arabic files. Grade and attribution are copied as HadeethEnc worded them. The app does not invent a book number or a universal grade.
- Duas: the existing 15 Quran passages and 12 HadeethEnc entries. No new dua text was added.

Nothing in this list is downloaded at lookup time. Religious lookup does not use the network.

## What leaves the device

Only a general companion question, and only when remote AI is on and a token is saved.

- The request is the system instruction plus the current user message. Older turns are not sent.
- If a category is relevant and currently allowed, a short fact string is placed in that same user message. Photos are never in it. Notes are never in it.
- The token is sent as the Authorization header. It is not written into the JSON body and it is not logged.
- Quran, Hadith, dua, cycle status, and symptom logging do not call Hugging Face.
- Clearing the conversation deletes companion rows only.

## Limits

- Routing is keyword matching. It can miss a paraphrase, and the word "verse" is treated as a Quran lookup.
- "Explain this ayah" is refused. The app does not add a model tafsir next to the quotation.
- Search is not a scholar's similarity judgement. Three contains-matches can miss a relevant ayah or include a weak one. They are labelled as search matches.
- A Hadith id is used only when the question ends with that id, so a stray number does not replace the search.
- The hosted model can still be wrong about ordinary topics. It is not a doctor, a therapist, or a scholar.
- English remains required for model calls. A local Quran, Hadith, or dua lookup may include Arabic because that text never goes to the model.
- Room stays at version 8. No table was added for context.
- This was not installed on a phone. Streaming, the token screen, and a real Hugging Face error still need the device checklist.

## Tests

Unit tests cover consent per category, empty context, revocation before and after facts are read, fact minimisation, exact bundled ayah text, Hadith grade wording, dua text, fatwa refusal, retry without a duplicate user line, and the 401, 429, and 5xx messages. They use the bundled assets or mocks. No Hugging Face token is in the tests.
