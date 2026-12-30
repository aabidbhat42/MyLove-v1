# Phase 3 Progress — AI Companion Foundation

**Status: IN PROGRESS**

## Implemented
- Provider abstraction, consent policy, intent routing, deterministic cycle answers, confirmation before writes, religious-content block
- Companion chat UI
- Hugging Face Inference Providers client for `meta-llama/Llama-3.2-3B-Instruct`
- Endpoint: `POST https://router.huggingface.co/v1/chat/completions`
- Streaming:
  - Request sets `stream: true`
  - Response is OpenAI-compatible Server-Sent Events
  - Incremental text is `choices[0].delta.content`
  - Stream ends with `data: [DONE]`
  - Incomplete lines are buffered. Malformed events are errors. Partial text is not treated as a completed response
  - UI shows Thinking before the first token, then the text as it arrives, and keeps the latest response in view
  - Stop cancels generation, keeps received text, and marks it interrupted
- Unconfigured streaming sets `providerUnavailable`. Verified by CI run https://github.com/aabidbhat42/MyLove-v1/actions/runs/52590480761 on `109f68f630cf08f93eada992bb3c7ae365482108` (debug APK, unit tests, and the lint step completed successfully).
- English-only identification still runs before any network call
- Token storage remains Android Keystore-backed AES-GCM. Consent stays in DataStore
- Local transcript:
  - Room table `companion_messages`, database version 2, explicit `MIGRATION_1_2`
  - Restored when the companion screen opens. New ids continue after the highest saved id
  - Blank in-progress placeholders are not stored
  - The model request is unchanged: only the current user message is sent. Saved turns are not replayed to Hugging Face
- Clear conversation:
  - A Clear conversation action on the companion screen asks for confirmation first
  - Confirming deletes rows from `companion_messages` only
  - Period, mood, symptom, sleep, memory, and special-date records are not part of that delete
  - The visible transcript is emptied only after the delete succeeds, and the next message id starts again at 1
  - Cancelling the dialog does not delete anything
  - A failed delete leaves the transcript on screen and does not reset message ids
  - Credentials, encrypted token storage, and AI consent are not modified

## Limitations
- A turn that is still streaming is saved when that turn finishes or is stopped. Killing the app mid-token can drop that unfinished turn
- Romanized detection is a supplement to Lingua. Unusual romanizations can be missed
- On-device inference is not implemented and is not claimed
- A stream that ends without `[DONE]` is an error, even if some text arrived

## Not yet implemented in this phase
- Verified Quran, Hadith, and dua retrieval was not part of Phase 3. Phase 7 reads those bundled files locally. See `docs/PHASE7_PROGRESS.md`. The Phase 3 block on model-written religious text is still in place for explanations and rulings.
- On-device inference is not implemented and is not claimed

## Later update
Phase 7 adds consented personal context and local religious lookup on top of this foundation. The implementation history above is unchanged. Saved turns are still not replayed to Hugging Face.

## Notes
Phase 1 and Phase 2 behaviour is unchanged. The version 2 migration only adds a table. No credentials are embedded. Streaming tests use mocked SSE. No real token is used in CI. Transcript persistence compiled and its unit tests passed in CI run https://github.com/aabidbhat42/MyLove-v1/actions/runs/52592682910 on `7778f9d44dce5aeb94727a9545fed02d6d8f75e1` (debug APK, unit tests, lint step). The migration itself was not executed on a device or emulator. Clear-conversation unit tests cover a full delete, cancelling the dialog, leaving unrelated rows untouched, saving a new message afterwards, and a failed delete. Those tests, the debug APK build, and lint passed in CI run https://github.com/aabidbhat42/MyLove-v1/actions/runs/52595238800 on `5634bfdee5ea44dcb6498d85697d3066175f7ce7`.
