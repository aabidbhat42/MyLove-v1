# AI Model Assessment — MyLove v1

## Legacy
No Hugging Face model was integrated in MyLoveApp2. DeepSeek API was used. All DeepSeek references are removed from this rebuild.

## Chosen direction
**Primary candidate:** Qwen2.5-Instruct family (Apache 2.0)
- Strong instruction following and tool calling
- Multilingual (including Urdu/Arabic support potential)
- Available in sizes suitable for mobile (1.5B–7B) and larger for remote
- GGUF quantizations available for on-device experimentation
- Hugging Face Inference API or Endpoints for remote use

**Alternatives considered:** Gemma 2/3, Llama 3.1/3.2, Mistral/Ministral (all have open weights on HF).

## Architecture principles
- Provider abstraction so the concrete model can be swapped without rewriting the app.
- Local-first preference. Remote calls only with explicit user consent.
- No API keys in source or APK.
- Cycle calculations stay deterministic and outside the LLM.
- Quran/Hadith content retrieved from verified sources, never generated.
- Explicit confirmation before any data-modifying action.

## Next implementation
1. AI provider interface
2. Consent & safety layer
3. Intent routing + tool definitions
4. Optional Hugging Face Inference client (user-supplied token or backend proxy)
