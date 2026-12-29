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
- CycleRepository (observes periods, symptoms, moods; logs period start/end; logs symptoms with severity; logs moods with intensity)
- CycleViewModel with combined UI state
- CycleScreen:
  - Predictions card
  - Period start/end buttons
  - Period history list
  - Symptom logging with severity slider (1–5) and recent history
  - Mood logging with intensity slider (1–5) and recent history
- Wired into bottom navigation
- Unit tests for CycleEngine:
  - empty entries
  - single open period
  - two periods average and next
  - irregular (too short) cycles ignored
  - too long cycles ignored
  - completed period not on period after end
  - multiple valid cycles averaged

## Remaining for Phase 2
- Interactive calendar view (day selection / visual calendar grid)
- Flow intensity logging on period entries
- Notes on symptoms and moods

## Notes
Severity and intensity are clamped to 1–5 in the repository. Existing prediction and logging behaviour is preserved.
