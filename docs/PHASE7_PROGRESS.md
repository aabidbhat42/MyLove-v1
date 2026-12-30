# Phase 7 progress

**Status: IMPLEMENTED — AUTOMATED CHECKS PASSED — DEVICE VERIFICATION PENDING.**

The phone build is commit `70d119185511d3576f2e39f66d111311b64d069a`. Debug APK build and unit tests passed: https://github.com/aabidbhat42/MyLove-v1/actions/runs/52706420619. That run uploads the `app-debug` artifact (zip about 112 MB, not expired). The Lint step is green, but the workflow ends the lint command with `|| true`, so a lint problem would not fail the run. The phone checks in `docs/PHASE7_DEVICE_TEST_CHECKLIST.md` have not been done.

Earlier automated runs, before the three audit fixes: https://github.com/aabidbhat42/MyLove-v1/actions/runs/52702437188 on `d90b80dd05215f0f608a2a68c45e3f38a728813a`, and https://github.com/aabidbhat42/MyLove-v1/actions/runs/52703590674 on `5d897cd03e18ee1216f76d0e35599b275ef18585`. Install the APK from run 52706420619, not those earlier runs.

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

## Device-verification gate

Audited on `5d897cd03e18ee1216f76d0e35599b275ef18585` before the fixes below. No phone was used. Every box in `docs/PHASE7_DEVICE_TEST_CHECKLIST.md` is still pending.

Code inspection found three defects, and those are fixed in this commit:

- A Quran, Hadith, or dua question that also contained a personal-data phrase, such as "my sleep", was refused when that category was off. The lookup never left the phone, but it did not run. Those three intents now carry no personal context, so consent cannot block them and the records are not read.
- A Hadith or dua found by words was shown in the same shape as an exact id or citation. Keyword results now start with "Search matches". An exact HadeethEnc id, and a dua cited as a single stored `surah:ayah`, do not.
- Stop could lose to a token that arrived at the same time, because the in-flight job was still allowed to replace the screen. Stop now invalidates that job and keeps the partial text as interrupted.

Not changed, because the code and tests already match the intended rule:

- Consent is checked before facts are read, again after they are read, and again inside the provider call. A call that has already started cannot be pulled off the network.
- Retry removes the previous companion reply and does not add a second copy of the same user line. It goes through routing and consent again.
- The token is stored as ciphertext, sent only as the Authorization header, and is not written into the message JSON, the transcript, or a log statement in this code. Settings shows "A token is saved on this device." and clears the field after save.
- The hosted model is not called for Quran, Hadith, dua, fatwa, tafsir, or a cycle-only question. Cycle-only answers still require remote AI and cycle sharing to be on, because that was the existing consent rule. The answer text comes from CycleEngine.
- Arabic and English religious lines are copied from the bundled files. The app does not rewrite them.
- Missing token, rejected token, rate limit, and no-connection use separate sentences. A failure is not sent again by itself.

The workflow runs lint, then `|| true`, so a lint failure does not fail GitHub Actions. Build and unit tests do fail the run. No signing config and no application id were changed for this gate.

## Tests

Unit tests cover consent per category, empty context, revocation before and after facts are read, fact minimisation, exact bundled ayah text, Hadith grade wording, dua text, fatwa refusal, retry without a duplicate user line, and the 401, 429, and 5xx messages. They use the bundled assets or mocks. No Hugging Face token is in the tests.
