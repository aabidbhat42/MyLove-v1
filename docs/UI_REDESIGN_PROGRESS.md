# UI redesign progress

## Direction

Light theme uses warm ivory (`#F7F1E8`) and cream surfaces, sage (`#3F5C45`) as the primary, and muted rose for cycle content. Dark theme uses a forest charcoal rather than plain grey. Cards use the theme’s container colours instead of the same grey on grey. Corners are shared through `MaterialTheme.shapes`.

Theme follows the system by default. Settings has working Light, Dark, and System choices stored in DataStore.

## Screens

- Home is a shorter dashboard: greeting, date, prayer, cycle, sleep, memory, and icon actions for period, prayer, tasbih, Quran, memories, and sleep. A location problem is one line plus a tap through, not the whole page.
- Cycle uses a rose summary, a coloured month, and confirmation before logging.
- Prayer keeps its existing controls and now states the location source.
- Settings leads with the on-device model. The Hugging Face token is shown only after remote AI is turned on.
- Quran, Hadith, tasbih, duas, memories, and sleep inherit the theme. Their text, sources, and licences were not rewritten.

## Not done

The phone photos from 30 December 2026, 16:34–16:36 IST, still show the previous interface: the generic “Location is unavailable” sentence, cycle rows of dashes, and the Hugging Face token field. Those strings are no longer in this source. CI for `b563fad` failed before it uploaded an APK, so that run could not have been the build in the photos.

Automated checks for `6fc4d5a` passed on https://github.com/aabidbhat42/MyLove-v1/actions/runs/52742779319: debug APK, unit tests, lint, and an unsigned release (`SIGNED=no`, SHA-256 `12c704158e5d7ac1a41a8548de0e43545a5208368e0bb0120583465705421d7c`). Install the `app-debug` artifact from that run. Uninstall an older debug build first if Android refuses the install; the runner debug key is not stable, and backup is off, so uninstall deletes local data.

No phone screenshots of the new theme. No check of large text, RTL Arabic, or every screen size. The app is not release-ready. Phase 7 and Phase 8 stay open.
