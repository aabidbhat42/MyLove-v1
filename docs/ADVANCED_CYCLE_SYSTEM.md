# Advanced cycle system

Status: the cycle section is implemented in the repository and is not a medical device. The logging expansion in this pass raises Room from version 9 to version 10. No phone check of that migration was completed. Phase 7 and Phase 8 stay open. This is not release-ready.

Commit `7b34550e9549562dd9b52ff9b902282028239f99` passed debug, unit tests, lint, and unsigned release on https://github.com/aabidbhat42/MyLove-v1/actions/runs/52920829153. That run's `app-release-unsigned.apk` is `SIGNED=no`, SHA-256 `e43ac22ecc0c9f132ca9815f9f09a53d7ea58d0408014f6e269dd1ecb80dddf1`. Its debug certificate was a one-off runner key and does not match later artifacts. Do not install a newer APK over that install. See `docs/CI_DEBUG_SIGNING.md`.

## What already worked

Period start and end, overlap rejection, flow on the open period, symptom and mood rows, and a mean of cycle lengths between 15 and 60 days. Home already showed a cycle line from `CycleEngine`. Those rows were not deleted.

## What was incomplete

The screen was one calendar. Predictions used a mean and showed a fertile window from a fixed offset even when history was thin. Empty averages were easy to misread. There was no history questionnaire, no daily check-in, no variability range, no insight that pointed at the rows behind it, and no private export.

## Data model

Room stays at an explicit migration. Version 8 became version 9, then version 10. There is no destructive fallback.

- `period_entries` gained `datesExact` (default 1) in version 9. Existing start, end, flow, and notes stay.
- `symptom_entries` gained optional `timeLabel` and `durationMinutes` in version 9, and `ongoing` (default 0) in version 10.
- `daily_checkins` was added in version 9. Version 10 adds nullable `hydration`, `basalTemperatureC`, `sexualActivity`, and `ovulationObservation`.
- `cycle_profile` was added in version 9.
- `custom_symptoms` and `symptom_favourites` were added in version 10.

A previous start whose end date was not known is stored with flow `unknown`. It can form a cycle length. It is not used as a bleeding length. The note on the row says that.

## Privacy

Records stay in the local database. There is no account and no analytics SDK. Export is a share sheet the user opens. Delete cycle data removes periods, check-ins, cycle symptoms, cycle moods, the profile, custom symptom names, and favourites. Sleep, memories, and conversations stay. Reminder notifications use a generic public lock-screen line. The companion still receives only the short engine summary, and only when cycle consent is already on. The model does not calculate dates. Sexual activity is omitted unless the user selects a value.

## Earlier pass

The engine, migration, onboarding, reminders, and export were already in the branch before the logging expansion:

- Today’s dashboard uses the cycle palette, a progress ring only when a real median and cycle day exist, and median, variation, and bleeding length only when those numbers exist.
- Logging stores each selected symptom with its own severity, optional time, duration, and note. Appetite, exercise, wellbeing, travel, illness, and stress are saved on the daily check-in. A search field filters the symptom list.
- History can be filtered by year, open periods, and a symptom name. The underlying rows are not deleted by a filter.
- Insights charts cycle length, bleeding length, pain, and symptom counts from saved rows. Empty charts stay empty.
- Profile edits the questionnaire answers later, including the user-reported health background. Those answers are still not diagnoses.
- Period start and end from a calendar day ask for confirmation first.

## Logging library

- The named library has 87 observations. 72 appear in the picker, in the bleeding, pain, digestion, skin, vaginal, urinary, mood, concentration, energy, sleep, appetite, sexual-wellbeing, and general groups. Older keys such as `cramps` still use the same labels.
- A custom name is stored in `custom_symptoms`. A one-letter name is rejected, and so is a name that would collide with the library. The name cannot be deleted while a saved day still uses it.
- Favourites are shortcuts only. Selecting a favourite does not create a log.
- A symptom can be marked ongoing. Temperature outside 34.0–40.0 °C is refused. Hydration, basal temperature, sexual activity, and an ovulation note do not change the period date or the fertile-window estimate.
- Today shows “not logged” when a field was not saved. It does not invent a cycle day, a countdown, or a fertile window.

Life-stage modes, PDF reports, and a full backup of photos plus the database are not in this pass. The checklist in `docs/CYCLE_DEVICE_TEST_CHECKLIST.md` is still unchecked.

## Visual pass

The Cycle screens now share one set of cards, a two-row section nav, and a cycle ring. The ring stays empty unless a cycle day and a median both exist. Today lists only fields that were saved. The calendar uses a filled day for a recorded period and a border for an estimate. Logging is split into period, symptoms, mood, wellbeing, and fertility, with one symptom category visible at a time. History cards expand. Insights charts are drawn from saved rows and can be tapped. Notification permission is requested only when reminders are turned on. Light, dark, and system theme follow the app theme. None of this was checked on a phone.

