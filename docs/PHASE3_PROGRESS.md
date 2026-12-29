# Phase 3 Progress — AI Companion Foundation

**Status: IN PROGRESS**

## Implemented
- Provider abstraction (`AiProvider`, `AiRequest`, `AiResult`, `AiError`)
- Consent policy that blocks cycle, mood, sleep, and memory transmission unless remote calls and the specific category are enabled
- Persistent AI consent in DataStore. Every flag defaults to OFF
- Settings disclosures and toggles
- Intent router, deterministic cycle answers, confirmation before symptom writes, religious-content block
- Companion chat UI. Conversation is in memory only
- Hugging Face Inference Providers client:
  - Model: `meta-llama/Llama-3.2-3B-Instruct`
  - Endpoint: `POST https://router.huggingface.co/v1/chat/completions`
  - User-supplied token stored in DataStore. Not in source, Git, or the APK
  - Timeouts, cancellation-safe transport, status mapping for auth, rate limit, unavailable model, and server errors
  - Real response parsing. Empty or malformed output is a failure, not a fabricated answer
  - No personal cycle, mood, sleep, or memory data is added to the request
- Unit tests with a fake transport. No real token is used in CI

## Chat UI and the model
The chat UI is connected to the real client when a token is saved and remote AI is allowed. Without a token, the provider returns not-configured. No simulated success is returned.

## Limitations
- Conversation is not persisted
- Streaming is not implemented
- Token is stored in DataStore on device, not in an encrypted store
- On-device inference is not implemented and is not claimed
- Qwen2.5-7B-Instruct is not used because it is not deployed on Inference Providers

## Not yet implemented
- Streaming responses
- Persistent chat storage
- On-device inference
- Verified Quran/Hadith retrieval

## Notes
Phase 1 and Phase 2 behaviour is unchanged. No database migration. No credentials are embedded.
