# Phase 2 Progress — Cycle Module

## Completed
- Deterministic CycleEngine with:
  - Average cycle length calculation
  - Average period length
  - Current cycle day
  - Next period prediction
  - Fertile window estimation
  - On-period status
- CycleRepository (observes periods, logs period start and end, logs symptoms and moods)
- CycleViewModel with UI state
- CycleScreen showing predictions, period start/end buttons, and symptom/mood input fields
- Wired into bottom navigation
- Unit tests for CycleEngine (empty, single open period, two periods, irregular cycles)
- PeriodDao updated with update() and getOpenPeriod()

## Next steps for Phase 2
- Calendar view of past periods
- Severity / intensity selectors for symptoms and moods
- History list of logged symptoms and moods
- Edge-case handling and more unit tests

## Notes
CI was green after Phase 1 resource fixes. Cycle module builds on the existing Room entities and DAOs.
