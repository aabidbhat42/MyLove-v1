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
- Companion chat UI:
  - Material 3 conversation layout with distinct user and companion messages
  - Input and send, empty state, suggested prompts
  - Loading indicator with stop, error and unavailable-provider states
  - Scrollable history, keyboard padding, light and dark theme via Material 3
  - Opened from Home. The five bottom-navigation destinations are unchanged
- Conversation is in memory only. `CompanionInteractor` reuses `AiCoordinator`, consent, and routing
- Cycle questions are answered by `CycleEngine` when consent allows. They are never calculated by an LLM
- Symptom logging waits for explicit confirmation before writing
- Religious questions show the verified-source limitation. No verse or Hadith is invented
- Duplicate sends are ignored while a request is in progress. Cancel stops the in-flight job
- Unit tests for empty state, user message, unavailable provider, cycle engine path, consent denial, religious block, confirmation, duplicate send, and cancel

## Chat UI and the model
The chat UI is **not** connected to a real model. General messages receive an honest not-connected state. No simulated AI success is returned.

## Limitations
- Conversation is not persisted
- No Hugging Face network client, token management, streaming, or on-device inference
- DataStore persistence is covered by the mapper and an in-memory store. Instrumented DataStore tests are not in this increment
- Suggested prompts that are not cycle questions currently end in the unavailable-provider state

## Not yet implemented
- Hugging Face Inference client (user token or backend proxy; no credentials in the APK)
- Streaming responses
- Persistent chat storage
- On-device inference

## Notes
Qwen2.5-Instruct remains the assessed remote candidate (Apache 2.0). No API keys are embedded. Phase 1 and Phase 2 behaviour is unchanged. No database migration.
