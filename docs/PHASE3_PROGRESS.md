# Phase 3 Progress — AI Companion Foundation

**Status: IN PROGRESS**

## Implemented
- Provider abstraction, consent policy, intent routing, deterministic cycle answers, confirmation before writes, religious-content block
- Companion chat UI. Conversation is in memory only
- Hugging Face Inference Providers client for `meta-llama/Llama-3.2-3B-Instruct`
- Endpoint: `POST https://router.huggingface.co/v1/chat/completions`
- English-only is an application rule, not a claim that the model is English-only
- Language identification before any remote request:
  - Library: Lingua 1.2.2, Apache-2.0, offline, low-accuracy mode, restricted to English, Hindi, Urdu, and Arabic
  - English confidence threshold: 0.80
  - Mixed-language threshold: any other language at 0.20 or above is rejected
  - Non-Latin scripts are rejected immediately
  - Roman Urdu and Roman Hindi are rejected by a secondary romanized-token signal, because Lingua models are trained on native scripts
  - Uncertain or failed detection does not send the message and asks the user to rephrase in English
- Token storage remains Android Keystore-backed AES-GCM. Consent stays in DataStore

## Limitations
- Conversation is not persisted
- Streaming is not implemented
- Romanized detection is a supplement to Lingua, not a full romanized language model. Unusual romanizations can be missed or, rarely, a normal English sentence with those tokens can be rejected
- On-device inference is not implemented and is not claimed

## Not yet implemented
- Streaming responses
- Persistent chat storage
- Verified Quran/Hadith retrieval

## Notes
Phase 1 and Phase 2 behaviour is unchanged. No database migration. No credentials are embedded.
