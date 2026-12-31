# Cycle engine and predictions

`CycleEngine.predict` is still the function Home and the companion call. It now returns the result of `CycleIntelligence`. The engine is deterministic. It does not call a model.

## Definitions

- Cycle length: days from one period start to the next period start.
- Period duration: inclusive days from a saved start to a saved end. Flow `spotting` or `unknown` is left out of the bleeding-length average.
- Usable cycle: 15 to 60 days. Shorter and longer gaps stay in history and are labelled as unused. A 90-day gap is not silently deleted and is not treated as a normal cycle, because it is often a missed record.
- Statistic: the median of the most recent six usable cycles. The mean of that same window is still exposed as `averageCycleLength` so older screens keep a number. The prediction uses the median.
- Range: one completed cycle uses plus or minus 2 days. Two cycles use at least 2 days. Three or more use the median absolute deviation, and widen further when the shortest-to-longest gap is more than 9 days.
- A length the user typed is used only when no usable completed cycle exists, and it is labelled “Entered by you”. It is ignored outside 15 to 60 days.

No percentage score is invented. The words are: not estimated, entered by you, very limited, limited, moderate, more stable.

## Fertile window

Shown only when at least three usable cycles exist and their spread is 9 days or less.

- Estimated ovulation = median next period minus 14 days. Fourteen days is a common luteal approximation, not a measurement.
- Fertile window = that day and the five days before it. Wilcox, Weinberg, and Baird, New England Journal of Medicine 1995;333:1517-1521, described a six-day window ending on ovulation in their study.
- A positive ovulation test the user saves is shown as their note. It does not move the estimate.
- The text says this is not contraception and does not confirm ovulation. Variable history hides the narrow window.

## Phases

Menstrual means today is inside a saved period. The other names are calendar labels from that window. If the window is hidden, the phase is hidden. The app does not claim to measure hormones.

## Insights and notices

Insights are rules over saved rows: a symptom logged more often in the five days before period starts than on other days, across at least two cycles and at least three of those days; a median cycle-length shift of 3 or more days when six usable cycles exist; a bleeding-length change; pain scores of 7 or higher on at least three period days across two cycles. Each line includes the counts. Fewer than three cycles is marked preliminary. Correlation is not called a cause.

Notices quote published bounds and tell the user they are not a diagnosis:

- FIGO 2018 (Munro et al.): frequency 24–38 days, bleeding duration 8 days or less, regularity about 7–9 days of variation by age.
- NHS Periods, page last reviewed 5 January 2023: about every 21–35 days, bleeding often 2–7 days; bleeding between periods, after sex, or after menopause needs a doctor.
- NHS Heavy periods, page last reviewed 19 September 2024: see a GP when heavy bleeding or severe pain affects life.

Sources were checked on 31 December 2026. The NHS periods page listed its next review as January 2026, so that page may be overdue for an NHS update. The app does not invent a replacement threshold.

## Tests

Unit tests cover empty history, one period, a user-entered length, two and six cycles, unused outliers, irregular fertile suppression, a stable fertile window, a leap-year boundary, unknown ends, a symptom insight, report error, reminder on/off, export wording, and migration of an existing period row. They do not open a phone database.
