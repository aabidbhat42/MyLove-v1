# Phase 3 Progress — AI Companion Foundation

**Status: IN PROGRESS**

## Implemented
- Provider abstraction, consent policy, intent routing, deterministic cycle answers, confirmation before writes, religious-content block
- Companion chat UI. Conversation is in memory only
- Hugging Face Inference Providers client for `meta-llama/Llama-3.2-3B-Instruct`
- Endpoint: `POST https://router.huggingface.co/v1/chat/completions`
- English-only is an application rule, not a claim that the model is English-only:
  - system instruction requires English replies
  - non-Latin scripts are refused in English before any network call
  - Companion UI discloses English-only support
- Token storage:
  - AES-GCM ciphertext in a private preferences file
  - key held in Android Keystore
  - consent flags remain in DataStore
  - missing, invalid, or unreadable tokens return not-configured and the bad value is cleared
  - no token in source, Git, APK, logs, or test fixtures
- Unit tests for language restriction, token encryption, missing/corrupt token, provider errors, and consent denial

## Limitations
- Conversation is not persisted
- Streaming is not implemented
- Latin-script non-English text is not reliably detected; script-based checks cover Arabic, Urdu, Hindi, and other non-Latin scripts
- On-device inference is not implemented and is not claimed

## Not yet implemented
- Streaming responses
- Persistent chat storage
- Verified Quran/Hadith retrieval

## Notes
Phase 1 and Phase 2 behaviour is unchanged. No database migration. No credentials are embedded.
