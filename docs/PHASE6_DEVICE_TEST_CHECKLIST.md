# Phase 6 device checklist

These checks have not been run. Install the debug build and use the phone's local time. A failure means the result does not match the expected line.

## 1. Start a sleep session

1. Open Home and tap Sleep.
2. Tap Start sleep.

Expected: the screen says a session is open and shows the current time.

Failure: nothing changes, or two open sessions appear.

## 2. Close and reopen during sleep

1. Start a session.
2. Leave the app and open it again.

Expected: the same session is still open.

Failure: the session is gone or completed by itself.

## 3. End the session

1. Tap Wake up.

Expected: the session shows a bedtime, a wake time, and a duration. The duration is not negative.

Failure: it stays open, or the duration is missing for a completed night.

## 4. Edit an old night

1. Tap Add a past night or Edit.
2. Change the times and save.

Expected: the history shows the edited times.

Failure: the old times remain or the entry disappears.

## 5. Invalid times

1. Enter a wake time before the bedtime and tap Save.

Expected: the app explains the problem and does not save that entry.

Failure: a negative duration is saved.

## 6. Overnight sleep

1. Save a bedtime late at night and a wake time the next morning.

Expected: the duration counts across midnight.

Failure: the app rejects a real overnight night or shows a negative duration.

## 7. History and average

1. Save two completed nights in the last week.
2. Leave one night out.

Expected: the average uses the completed nights only. The missing night is not treated as zero.

Failure: the average becomes zero or includes the open session.

## 8. Bedtime reminder

1. Open Reminders.
2. Read the explanation, allow notifications, and turn bedtime on.
3. Save a time and at least one day.

Expected: the switch stays on. The screen does not promise an exact time.

Failure: the app asks for notifications before you turn anything on, or it claims the reminder will arrive at the exact minute.

## 9. Wake-up reminder

Repeat test 8 for wake up.

Expected: bedtime and wake up can be set separately.

Failure: changing one changes the other.

## 10. Selected days

1. Turn off every day except one.

Expected: the reminder is planned for that weekday.

Failure: it is planned for a day you turned off, or for no day while one remains selected.

## 11. Hydration

1. Turn hydration on.
2. Set a daytime window and a 2 hour interval.

Expected: the app does not tell you how much water to drink. The window cannot end before it starts.

Failure: a medical water target appears, or an overnight window is accepted.

## 12. Quiet hours

1. Turn quiet hours on from 22:00 to 07:00.
2. Set a personal reminder at 23:00.

Expected: that reminder is not planned during quiet hours. A prayer reminder still is, unless you also enable the prayer quiet-hours switch.

Failure: a prayer you enabled disappears without that switch, or a 23:00 personal reminder is still planned.

## 13. Prayer notifications

1. In Islam, save a calculation method and coordinates.
2. Enable one prayer reminder.

Expected: the reminder uses that method and Asr setting. The text says the time is an estimate.

Failure: a prayer is scheduled with no location, or an adhan plays.

## 14. Missing prayer location

1. Clear the coordinates and turn off device location.
2. Enable a prayer reminder.

Expected: the app explains that it cannot calculate the time. No prayer notification is planned.

Failure: a prayer time appears from a guessed city.

## 15. Deny notification permission

1. Turn a reminder on and refuse permission.

Expected: the app stays usable and says notifications will not appear. It does not ask again at the next launch.

Failure: the app closes, or it asks for permission every time Home opens.

## 16. Personal reminder

1. Add a reminder with a title and a description.
2. Turn it off, then on.
3. Delete it and confirm.

Expected: the description is not in the notification. Delete removes it.

Failure: the description appears in the notification, or delete removes a different reminder.

## 17. Update and cancel

1. Change a reminder's time.
2. Turn it off.

Expected: only one reminder remains planned, and turning it off removes it.

Failure: both the old and new times notify.

## 18. Reboot

1. Enable a future reminder.
2. Restart the phone.

Expected: Android still has the planned reminder. It may arrive late. This app does not use an exact alarm.

Failure: the app required an exact-alarm permission, or a deleted reminder still appears.

## 19. Time zone

1. Enable a reminder.
2. Change the phone's time zone and open the app.

Expected: the next planned local time follows the new zone after the app opens.

Failure: the app crashes, or an old entry's typed clock time is rewritten.

## 20. Notification privacy

1. Trigger a bedtime, prayer, and personal reminder if you can wait or set a near time.

Expected: you see a short title only. No sleep note, cycle detail, memory, or private description is shown.

Failure: any of that private text is visible in the notification.

## 21. Home navigation

1. From Home, open prayer, tasbih, sleep, memories, cycle, and reminders.

Expected: each shortcut opens the existing screen, not a second copy of the feature.

Failure: a shortcut opens a blank page or loses the bottom navigation.

## 22. Dark mode and large text

1. Use dark mode and the largest text size.
2. Open Home, Sleep, and Reminders.

Expected: text can be read and buttons can be tapped.

Failure: text is cut off or a control cannot be reached.

## 23. Upgrade an existing install

Use a phone that already has the older app and a saved sleep row, if you have one. Install this build without clearing storage.

Expected: the old sleep row, periods, memories, Quran progress, and companion messages are still there.

Failure: old data is missing or the app cannot open its database.
