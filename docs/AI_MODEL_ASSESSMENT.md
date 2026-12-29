# AI Model Assessment — MyLove v1

## Legacy
No Hugging Face model was integrated in MyLoveApp2. DeepSeek API was used. All DeepSeek references are removed from this rebuild.

## Selection for the first hosted integration
**Selected model ID:** `meta-llama/Llama-3.2-3B-Instruct`

Verified against the model card and Inference Providers docs:
- License: Llama 3.2 Community License. Commercial use is allowed with restrictions, including a 700 million monthly active user threshold and an acceptable-use policy. Not Apache 2.0.
- Languages: English is an officially supported language, along with German, French, Italian, Portuguese, Hindi, Spanish, and Thai. The model itself is not English-only.
- Context length: 128k tokens.
- Hosting: deployed for text generation on Hugging Face Inference Providers.
- Integration: hosted inference only. No model weights are downloaded into the app.

## English-only product rule
The companion is restricted to English at the application layer. The system instruction requires English replies. Non-Latin scripts are refused in English before a network call. This is not a claim that the selected model is English-only.

## Why not Qwen2.5-7B-Instruct for this increment
`Qwen/Qwen2.5-7B-Instruct` remains a strong candidate: Apache 2.0, instruction-tuned, and multilingual across 29+ languages. Its model card currently says it is not deployed on Inference Providers, so it is not a practical hosted option for the first client.

## Alternatives
- `Qwen/Qwen2.5-7B-Instruct` — Apache 2.0, better multilingual coverage, not currently hosted on Inference Providers.
- `Qwen/Qwen2.5-72B-Instruct` — Qwen license, listed via OpenRouter.
- `google/gemma-3-4b-it` — Gemma license, broad multilingual support.
- `meta-llama/Llama-3.1-8B-Instruct` — larger Llama alternative, community license.

## API contract
- Endpoint type: Hugging Face Inference Providers, OpenAI-compatible chat completions
- URL: `POST https://router.huggingface.co/v1/chat/completions`
- Auth: `Authorization: Bearer <user token>`
- Body: `model`, `messages`, `max_tokens`, `stream: false`
- Response: `choices[0].message.content`
- Token is user-supplied. Ciphertext is stored on device. The AES key is in Android Keystore. It is not in source, Git, or the APK.

## Architecture principles
- Provider abstraction so the concrete model can be swapped without rewriting the app.
- Remote calls only with explicit user consent.
- No API keys in source or APK.
- Cycle calculations stay deterministic and outside the LLM.
- Quran/Hadith content is not generated.
- Explicit confirmation before any data-modifying action.
- On-device inference is not implemented and is not claimed.
