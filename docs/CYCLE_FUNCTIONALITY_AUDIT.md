# Cycle functionality audit

## What was wrong

The screen in the screenshots was not a broken calendar. It was a silent logger.

- Log start and log end always used today, not the selected calendar day.
- Log start inserted another row even when a period was already open. There was no message.
- Log end returned immediately when nothing was open, also with no message.
- Ending a period on the current day still shows “On a period”, because that end date includes today. With no message, it looked as if the button did nothing.
- Averages and the fertile window were dashes until enough history existed. One recorded cycle cannot produce a personal average.
- Flow chips were not tied to the open period.

Room was not wiped. Period rows are still updated by id. No migration was added.

## What changed

- Start and end use the selected date, after a confirmation dialog.
- `CycleRules` rejects a second open period, a start inside an existing period, an end with no open period, and an end before the start.
- The screen says what was saved or why it was refused. Ending today says that today still counts as a period day.
- A period row can be deleted after confirmation. That deletes only that row.
- Symptoms and mood use the selected date.
- Empty history uses sentences instead of dashes. The fertile window is labelled an estimate, not contraception.
- The calendar marks recorded days, predictions, and the fertile estimate differently, and month navigation is unchanged.

## Checks covered by unit tests

- Open-period rejection, overlap rejection, end before start, ending today, no open period.
- Existing `CycleEngine` tests for day count and averages.

## Not covered here

Room on a phone, restart, and the home card after a real log. Those are on the device checklist.
