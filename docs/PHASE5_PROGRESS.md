# Phase 5 progress

**Status: IMPLEMENTED — AUTOMATED CHECKS PASSED — DEVICE VERIFICATION PENDING.**

Debug APK, unit tests, and lint passed on the hardening commit `70eae7c7f695422b94c65c45ba3658c127783c75`: https://github.com/aabidbhat42/MyLove-v1/actions/runs/52691179974. That run uploads the `app-debug` artifact. None of the phone checks in `docs/PHASE5_DEVICE_TEST_CHECKLIST.md` have been done.

## What was already there

- `memories` and `special_dates` tables existed, but the screen was a placeholder and nothing could be saved from the app.
- `allowBackup` was already false. It was left false.
- Phase 4 is closed on `b603dd5`. This work does not change Quran text, prayer times, or Tasbih.

## Photos

- The system photo picker is used. No broad storage permission was added.
- A selected JPEG, PNG, or WebP file is copied into app-private storage. The original is not required later.
- The file name is a random id, not the title or a personal name.
- The copy is checked to make sure it decodes. HEIC and other types are refused.
- The Room row is written only after the copy succeeds. If the row cannot be written, the new file is removed.
- A second copy of the same file is refused using a content hash.
- Missing or unreadable files show “This photo is unavailable” instead of crashing.

## Albums, timeline, and search

- Memories are grouped by year and month. Empty months are not shown.
- Search covers the title, caption, tags, and album name. Filters cover album, uncategorised, favourites, and a date range.
- An album can be renamed and given a cover from one of its memories.
- Deleting an album keeps the photos unless the user chooses “Delete photos too”.
- Identical album names are blocked without regard to capital letters.

## Special dates

- Dates are created by the user. None are built in.
- A date can be once or every year.
- The next occurrence is calculated on the device’s local date. A past one-time date does not show a negative countdown.
- 29 February uses 28 February in a year that is not a leap year.
- Reminders are off until the user chooses the same day, the day before, or a week before.
- Notification permission is requested only after an explanation, and not at launch.
- The notification shows the title and date. It does not show the description or a photo.
- WorkManager schedules the reminder for 09:00 local time. Android may deliver it later. Exact alarms are not used.
- Editing or deleting a date replaces or cancels its scheduled work. A yearly date schedules the following year after the reminder runs.
- Opening the app also refreshes reminder times.

## Home

- Home shows the latest memory title and date, and the next special date with a countdown. It does not show the photo or the description.
- Tapping either one opens its detail screen.

## Privacy

- Photos and metadata stay on the device. Nothing in this phase uploads them.
- The AI companion was not given access to memories.
- Android backup remains off, so memories are not copied to Google backup. Clearing app data or uninstalling removes them. They do not move to a new phone by themselves.
- No new analytics and no new network calls were added.

## Database

- Room is version 7. `MIGRATION_6_7` adds columns and the `albums` table. It does not use a destructive migration.

## Tests

- Unit tests cover sorting, empty months, search, filters, album deletion, duplicate names, safe file names, leap day, countdown, reminder time, and the migration keeping an old caption.
- Photo picking, notifications, and an upgrade on an existing install were not run on a device.

Debug APK, unit tests, and lint passed on `e3ca8bff6af57c0b725ecec677c1531843219a25`: https://github.com/aabidbhat42/MyLove-v1/actions/runs/52687840940


## Hardening audit

- HEIC and HEIF are rejected with a message that names those formats. JPEG, PNG, and WebP remain the accepted types.
- A photo is copied to a temporary file first. A Room row is created only when you tap Save. If that row cannot be written, the copied file is removed.
- Leaving the editor, or starting another import, drops a photo that has not been saved. Cancelling the picker does nothing.
- Deleting a memory removes the database row before the file, so a failed row delete does not destroy the photo.
- Deleting an album keeps its photos unless a second confirmation says to delete them too.
- Reminders for the same day, the day before, and a week before are calculated at 09:00. Editing a date replaces its scheduled work. Deleting it cancels that work. The notification text is the title and date only.
- Migration 6 to 7 does not drop columns. The unit test now checks the old caption, location, occasion, album id, and special-date description.
- Photos stay in app-private storage. Backup is still off. The companion was not given the memory database. No storage permission was added.
- Earlier CI runs did not upload an APK. The workflow now uploads `app-debug` after a successful build and test run. That artifact does not exist for the older runs.

## Not included

- Pinch zoom, image editing, cloud sync, facial recognition, and AI captions.
- Exact-time alarms.
