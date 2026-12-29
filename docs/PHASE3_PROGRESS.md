# Phase 3 Progress — AI Companion Foundation

**Status: IN PROGRESS**

## Implemented
- Provider abstraction, consent policy, intent routing, deterministic cycle answers, confirmation before writes, religious-content block
- Companion chat UI. Conversation is in memory only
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
- English-only identification still runs before any network call
- Token storage remains Android Keystore-backed AES-GCM. Consent stays in DataStore

## Limitations
- Conversation is not persisted
- Romanized detection is a supplement to Lingua. Unusual romanizations can be missed
- On-device inference is not implemented and is not claimed
- A stream that ends without `[DONE]` is an error, even if some text arrived

## Not yet implemented
- Persistent chat storage
- Verified Quran/Hadith retrieval
- On-device inference

## Notes
Phase 1 and Phase 2 behaviour is unchanged. No database migration. No credentials are embedded. Streaming tests use mocked SSE. No real token is used in CI.
