# Phase 3 Progress — AI Companion Foundation

**Status: IN PROGRESS**

## Implemented in this increment
- Provider abstraction (`AiProvider`, `AiRequest`, `AiResult`, `AiError`) with cancellation-aware error type
- Consent policy that blocks cycle, mood, sleep, and memory transmission unless the user has enabled remote calls and the specific category
- Intent router:
  - cycle status routes to a deterministic tool (no LLM calculation)
  - symptom logging requires confirmation
  - religious content is blocked (no invented Quran, Hadith, or rulings)
- `UnavailableProvider` that returns `NotConfigured` instead of a fake model response
- `AiCoordinator` that applies consent and routing before any provider call
- Unit tests for consent, routing, provider, and coordinator

## Not yet implemented
- Hugging Face Inference client (token or backend proxy; no credentials in the APK)
- Streaming responses
- AI chat UI wired to a real provider
- DataStore-backed consent toggles in Settings
- On-device inference (not claimed)

## Notes
Qwen2.5-Instruct remains the assessed remote candidate (Apache 2.0). No API keys are embedded. Phase 1 and Phase 2 behaviour is unchanged. No database migration.
