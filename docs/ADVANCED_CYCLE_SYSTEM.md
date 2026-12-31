# Advanced cycle system

Status: implemented in the repository. Commit `7b34550e9549562dd9b52ff9b902282028239f99` passed debug, unit tests, lint, and unsigned release on https://github.com/aabidbhat42/MyLove-v1/actions/runs/52920829153. That run's `app-release-unsigned.apk` is `SIGNED=no`, SHA-256 `e43ac22ecc0c9f132ca9815f9f09a53d7ea58d0408014f6e269dd1ecb80dddf1`. Install `app-debug` from that run. No phone check was completed. Phase 7 and Phase 8 stay open. This is not a medical device and it is not release-ready.

## What already worked

Period start and end, overlap rejection, flow on the open period, symptom and mood rows, and a mean of cycle lengths between 15 and 60 days. Home already showed a cycle line from `CycleEngine`. Those rows were not deleted.

## What was incomplete

The screen was one calendar. Predictions used a mean and showed a fertile window from a fixed offset even when history was thin. Empty averages were easy to misread. There was no history questionnaire, no daily check-in, no variability range, no insight that pointed at the rows behind it, and no private export.

## Data model

Room stays at an explicit migration. Version 8 becomes version 9. There is no destructive fallback.

- `period_entries` gains `datesExact` (default 1). Existing start, end, flow, and notes stay.
- `symptom_entries` gains optional `timeLabel` and `durationMinutes`.
- `daily_checkins` is new: one row per date for flow, pain, energy, discharge, sleep, medication, and an optional ovulation-test note.
- `cycle_profile` is new: one local row for the questionnaire and reminder choices.

A previous start whose end date was not known is stored with flow `unknown`. It can form a cycle length. It is not used as a bleeding length. The note on the row says that.

## Privacy

Records stay in the local database. There is no account and no analytics SDK. Export is a share sheet the user opens. Delete cycle data removes periods, check-ins, cycle symptoms, cycle moods, and the profile. Sleep, memories, and conversations stay. Reminder notifications use a generic public lock-screen line. The companion still receives only the short engine summary, and only when cycle consent is already on. The model does not calculate dates.

## This pass

The engine, migration, onboarding, reminders, and export were already in the branch. This pass fills the gaps that still made the section thinner than the product spec:

- Today’s dashboard uses the cycle palette, a progress ring only when a real median and cycle day exist, and median, variation, and bleeding length only when those numbers exist.
- Logging stores each selected symptom with its own severity, optional time, duration, and note. Appetite, exercise, wellbeing, travel, illness, and stress are saved on the daily check-in. A search field filters the symptom list.
- History can be filtered by year, open periods, and a symptom name. The underlying rows are not deleted by a filter.
- Insights charts cycle length, bleeding length, pain, and symptom counts from saved rows. Empty charts stay empty.
- Profile edits the questionnaire answers later, including the user-reported health background. Those answers are still not diagnoses.
- Period start and end from a calendar day ask for confirmation first.

No Room version change. Existing period rows are not rewritten by this pass.

Phone checks remain open. Install, migration of a real database, notification permission, and the checklist in `docs/CYCLE_DEVICE_TEST_CHECKLIST.md` were not done on a phone.
