# Phase 2 Progress — Cycle Module

## Completed
- Deterministic CycleEngine with:
  - Average cycle length calculation
  - Average period length
  - Current cycle day
  - Next period prediction
  - Fertile window estimation
  - On-period status
  - Irregular cycle filtering (below 15 or above 60 days ignored)
- CycleRepository (observes periods, symptoms, moods; logs period start/end; logs symptoms with severity and notes; logs moods with intensity and notes; sets flow intensity on the open period)
- CycleViewModel with combined UI state
- CycleScreen:
  - Predictions card
  - Interactive month calendar with selectable days
  - Day markers: period, predicted period, fertile, selected
  - Period start/end buttons
  - Flow intensity chips (spotting / light / medium / heavy) persisted on the open period
  - Period history list including flow intensity
  - Symptom logging with severity slider (1–5), optional notes, and recent history showing notes
  - Mood logging with intensity slider (1–5), optional notes, and recent history showing notes
- Wired into bottom navigation
- Unit tests for CycleEngine:
  - empty entries
  - single open period
  - two periods average and next
  - irregular (too short) cycles ignored
  - too long cycles ignored
  - completed period not on period after end
  - multiple valid cycles averaged
- Unit tests for CycleCalendar:
  - month day generation
  - period day marking
  - fertile window marking
  - predicted period marking
  - open period membership

## Schema / migration
No schema change was required. `PeriodEntry.flowIntensity`, `SymptomEntry.notes`, and `MoodEntry.notes` already existed in version 1. Database remains at version 1. No destructive migration was used.

## Remaining for Phase 2
None of the three documented remaining items are left.

## Notes
Severity and intensity are clamped to 1–5 in the repository. Blank notes are stored as null. Existing prediction and logging behaviour is preserved. Phase 2 is implemented pending CI confirmation.
