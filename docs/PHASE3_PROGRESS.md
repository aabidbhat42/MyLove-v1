# Phase 3 Progress — AI Companion Foundation

**Status: IN PROGRESS**

## Implemented
- Provider abstraction (`AiProvider`, `AiRequest`, `AiResult`, `AiError`)
- Consent policy that blocks cycle, mood, sleep, and memory transmission unless remote calls and the specific category are enabled
- Persistent AI consent in DataStore via `UserPreferences`:
  - remote AI requests
  - cycle, mood, sleep, memory categories
  - every flag defaults to OFF
  - `AiCoordinator` reads `AiConsentStore.current()` on each prepare call, so changes apply without restart
- Settings screen with disclosures and toggles. Category toggles are disabled until remote AI is enabled
- Intent router (deterministic cycle tool, confirmation for symptom log, religious content blocked)
- `UnavailableProvider` / `HuggingFaceProvider` return not-configured or not-implemented. No fake responses
- Unit tests for consent defaults, independent categories, remote disabled, immediate permission changes, routing, and coordinator

## Limitations
- DataStore persistence is covered by the mapper (missing keys = off) and an in-memory store that matches the same contract. Instrumented DataStore tests are not in this increment
- No real Hugging Face network client
- No chat UI
- On-device inference is not implemented and is not claimed

## Not yet implemented
- Hugging Face Inference client (user token or backend proxy; no credentials in the APK)
- Streaming responses
- AI chat UI
- On-device inference

## Notes
Qwen2.5-Instruct remains the assessed remote candidate (Apache 2.0). No API keys are embedded. Phase 1 and Phase 2 behaviour is unchanged. No database migration.
