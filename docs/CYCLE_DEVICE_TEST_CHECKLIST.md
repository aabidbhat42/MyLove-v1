# Cycle device checklist

Install `app-debug` from the CI run for this commit. None of these were done on a phone in the session that wrote this file. Do not mark them from a green unit-test run.

- [ ] An existing period, symptom, and mood are still there after the upgrade.
- [ ] With no periods, the questionnaire appears. Skip leaves the dashboard empty of invented dates.
- [ ] Entering a past start and end shows that range on the calendar and in history.
- [ ] A second open period is refused, with a message.
- [ ] An end before the start is refused.
- [ ] Daily flow, pain, symptoms, mood, and notes for a selected date survive leaving the screen and reopening the app.
- [ ] Removing one symptom or one period does not remove the others.
- [ ] One saved period does not show a countdown or a fertile window.
- [ ] Several similar cycles show a median, a date range, and an estimated fertile window that says it is not contraception.
- [ ] A widely varying history does not show a narrow fertile window.
- [ ] Home uses the same period state as Cycle.
- [ ] Export shares text only when the button is tapped. The text does not say the app diagnosed a condition.
- [ ] A reminder, if notifications are allowed, does not put period details on the lock screen.
- [ ] Turning reminders off stops them.
- [ ] Delete cycle data removes cycle records and leaves memories and sleep.
- [ ] Light and dark text stay readable. Large text does not cover the last button.
- [ ] A selected symptom keeps its own severity, and an optional time or duration, after leaving the screen.
- [ ] Profile can change a user-reported health answer, and the export still says it is not a diagnosis.
- [ ] History filters hide non-matching cards without deleting them.
- [ ] Insights shows no chart until the matching records exist.
- [ ] A custom symptom can be added, logged on one day, and is still there after reopening. Removing it from that day does not remove other days.
- [ ] A favourite only changes the shortcut. It does not invent a symptom for today.
- [ ] Hydration, basal temperature, and an ovulation note save only when entered. Leaving sexual activity unset does not record an activity.
- [ ] A temperature that is not a number is refused, and the rest of the day is not saved.
- [ ] Existing periods from before this update are still listed after opening Cycle.
- [ ] Today shows a cycle day only when one can be calculated, and does not list empty health fields.
- [ ] Calendar recorded days look different from estimated days, and the legend matches them in light and dark mode.
- [ ] Logging shows one symptom category at a time, favourites, and a save button that stays visible.
- [ ] Opening Cycle does not ask for notification permission. Turning reminders on does.
- [ ] Large text still reaches the save button, and TalkBack can read the cycle ring and a chart bar.


