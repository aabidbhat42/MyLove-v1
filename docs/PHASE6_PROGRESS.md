# Phase 6 progress

**Status: IMPLEMENTED — AUTOMATED CHECKS PASSED — DEVICE VERIFICATION PENDING.**

Debug APK, unit tests, and lint passed on `3d8108c280b22235b3b37bb1000256db424061cc`: https://github.com/aabidbhat42/MyLove-v1/actions/runs/52698360557. That run uploads the `app-debug` artifact. The phone checks in `docs/PHASE6_DEVICE_TEST_CHECKLIST.md` have not been done.

## What was already there

- Sleep rows required both a bedtime and a wake time. The app could insert them, but there was no sleep screen.
- Home still said prayer, cycle, and reminders would appear later. It already showed the latest memory and the next special date.
- Special-date reminders already use WorkManager. They were left on their own worker.
- Prayer times, cycle prediction, and notification permission already existed.

## What this phase adds

- A sleep journal opened from Home and Settings. Start records the current local time. Wake completes that open row. A past night can be typed, edited, or deleted after confirmation.
- An open night is a row whose wake time is empty. Only one can be open. Closing the app does not clear it.
- Times are stored as local date-times without a time zone, which is the same model the old sleep table used. A later time-zone change does not rewrite old clock numbers.
- The summary averages only completed nights that ended in the last seven days. Missing nights are not counted as zero. It does not say a night was enough or not enough.
- Bedtime, wake-up, hydration, prayer, and personal reminders. All are off until enabled.
- Quiet hours can cross midnight. They skip bedtime, wake-up, hydration, and personal reminders. Prayer reminders are not skipped unless that separate switch is on.
- Prayer reminders reuse the existing calculation, Asr setting, and location. They are not scheduled when no location is available. No adhan audio was added.
- Personal reminders have a title, a private description, a time, and weekdays. The notification shows the title and the word Reminder, not the description.
- Home replaces the placeholder with prayer, optional cycle and sleep cards, the next reminder, and shortcuts. Cycle and sleep cards do not show notes, symptoms, or a fertile window.

## Notifications

- WorkManager one-time work is used. The next time is calculated when the reminder runs or when the app opens. Delivery is not exact and can be late.
- Intervals shorter than one hour are not offered. Short hydration intervals would be unreliable without exact alarms, which this app does not use.
- Notification permission is requested only after an explanation, and only when a reminder is turned on. It is not requested at launch.
- If permission is denied, the reminder stays off or saved without being scheduled, and the screen says notifications are off.
- Channels are separate for sleep, hydration, prayer, and personal reminders. Special-date notifications are unchanged.
- A clock or date change asks the scheduler to refresh. Android may delay that refresh. Opening the app also refreshes it. Reboot recovery uses WorkManager's saved work; no exact-alarm or boot permission was added.

## Database

- Room is version 8. `MIGRATION_7_8` copies existing sleep rows and adds `care_reminders`.
- The copy replaces the sleep table so the wake column can be empty. The copied values are kept. Other tables are not dropped.
- An upgrade on a phone that already has data still needs to be checked on a device. The unit test uses a temporary database, not an installed app.

## Privacy

- Sleep notes, reminder descriptions, cycle details, and memory text are not put in notifications.
- Nothing in this phase sends sleep, hydration, prayer settings, location, or reminders to Hugging Face.
- AI consent was not changed.
- No analytics, cloud sync, microphone, or sleep-sensor access was added.

## Not included

- Exact alarms, an alarm-clock screen, adhan audio, medication schedules, water-intake targets, and automatic sleep detection.
