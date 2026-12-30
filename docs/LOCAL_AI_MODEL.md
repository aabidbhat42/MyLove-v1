# On-device model

## Why the token screen existed

The companion was a client of the Hugging Face router (`https://router.huggingface.co/v1/chat/completions`) using `meta-llama/Llama-3.2-3B-Instruct`. That model is hosted. The app never downloaded its weights, so without a token it could not answer. Llama 3.2 is also gated and is not a file this app can legally redistribute or fetch without an approval token.

## What is downloaded now

| | |
|---|---|
| Repository | `litert-community/Qwen2.5-0.5B-Instruct` |
| Revision | `49bfd323c25c9dae2118906e1f3ffd16e0729b13` |
| File | `Qwen2.5-0.5B-Instruct_multi-prefill-seq_q8_ekv1280.task` |
| Size | 546,660,344 bytes (about 522 MB) |
| SHA-256 | `e608953f169aeb1bd7b9155fec2559825e08453fc209b84eda3a781ed0452fd2` |
| Licence | Apache-2.0, stated on the model card. The base model is `Qwen/Qwen2.5-0.5B-Instruct`, also Apache-2.0. Not gated. |
| Runtime | MediaPipe LLM Inference `com.google.mediapipe:tasks-genai:0.10.35`, CPU backend |
| Context | 1,280 tokens, which matches this task file |
| Storage | `filesDir/models/` (app-private). Not in Room. Not in the APK. |

The 1.5B Qwen task and `.litertlm` files are public too, but the model card’s own CPU figure for the int8 1.5B build is about 1.6 GB on disk and about 2.0 GB of RAM, measured on a flagship. The 0.5B int8 file is the variant that card documents for MediaPipe, at about 522 MB and about 1.3 GB RSS on an S24 Ultra. That is the safer choice for an ordinary phone. It is a weaker instruction model. Religious wording is still refused or read from the local Quran, Hadith, and dua files; the model is not the source of those texts.

No GGUF runtime was added. A llama.cpp build was not verified against this project’s NDK setup, and shipping an unverified native library only to show a download button would not make inference real.

## Behaviour

- Download starts only from the Settings button. Wi-Fi only is the default. Mobile data is a switch.
- The transfer can resume with an HTTP range if the host honours it. Pause keeps the partial file.
- The SHA-256 is checked before the file is marked ready. A mismatch deletes it.
- The weights stay in private storage and are not committed to git.
- Loading and generation run off the main thread. Stop cancels the MediaPipe session.
- Out-of-memory and load errors are reported. They do not switch over to Hugging Face.
- Remote Hugging Face remains optional, off by default, and labelled as remote. The token field is hidden until that switch is on.
- Category consent still defaults off. On-device, a category can be included without the remote switch. With remote on, the old rule remains: remote consent and the category are both required. Photos are still not sent.
- The system prompt says the model is software, not a person, and must not invent scripture or medical claims.

## What was actually run

Unit tests cover the download gate, checksum failure, resume range, cancellation, local routing with zero hosted calls, and on-device consent. They do not load `libllm_inference_engine_jni` and do not generate text.

CI run https://github.com/aabidbhat42/MyLove-v1/actions/runs/52741440472 on `b563fad` compiled the debug APK, then failed one unit test: `CompanionInteractorTest.generalMessage_showsProviderUnavailable`. The reply now says the on-device model is not downloaded and that nothing was sent. The test was still looking for the old words “not connected”. Lint and the unsigned release did not run on that commit.

Commit `6fc4d5a565772ce6ba690ae0ef48ab983632542c` updates that assertion and asks Android 11+ for a current location fix. CI https://github.com/aabidbhat42/MyLove-v1/actions/runs/52742779319 passed debug build, unit tests, lint (the workflow no longer hides lint with `|| true`), and the unsigned release. That run printed `SIGNED=no` and SHA-256 `12c704158e5d7ac1a41a8548de0e43545a5208368e0bb0120583465705421d7c` for `app-release-unsigned.apk`. Install `app-debug` from that run, not the unsigned release. A later documentation commit rebuilds the APK and changes the hash because the archive stores timestamps.

On-device generation is implemented against the MediaPipe 0.10.35 API and **not demonstrated on a phone**. The unit tests do not load the native library. Do not treat the companion as working until the device checklist is done.
