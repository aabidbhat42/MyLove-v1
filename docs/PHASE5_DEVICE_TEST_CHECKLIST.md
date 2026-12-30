# Phase 5 device checklist

These checks have not been run. Use a phone with the debug build installed. A failure means the result does not match the expected line.

## 1. Import a JPEG

1. Open Memories and tap Add a memory.
2. Choose a JPEG photo.
3. Add a title and a date, then tap Save.

Expected: the photo, title, and date appear on the detail screen.

Failure: the save is rejected, the photo is missing, or the app closes.

## 2. Import a PNG

Repeat test 1 with a PNG photo.

Expected: the PNG is saved and shown.

Failure: the PNG is rejected or shown as unavailable.

## 3. Import a WebP

Repeat test 1 with a WebP photo.

Expected: the WebP is saved and shown.

Failure: the WebP is rejected or shown as unavailable.

## 4. Select a HEIC photo, if you have one

1. Open Add a memory and choose a HEIC or HEIF photo.

Expected: the app says HEIC and HEIF photos are not supported. No memory is created.

Failure: a memory is saved, or the message does not mention HEIC.

## 5. Cancel photo selection

1. Open Add a memory and tap Choose a photo.
2. Close the picker without choosing.

Expected: you return to the form and no memory is added.

Failure: a memory or a blank photo appears.

## 6. Import the same photo twice

1. Save a photo.
2. Start another memory and choose that same photo.

Expected: the app says the photo is already saved. The timeline still has one copy.

Failure: two memories show the same photo, or the first one disappears.

## 7. Leave during import

1. Choose a large photo.
2. Leave Memories before tapping Save.

Expected: no new memory is saved. Returning does not add one by itself.

Failure: a memory appears without you tapping Save.

## 8. Rotate during import

1. Choose a photo so the preview is visible.
2. Rotate the phone.
3. Tap Save.

Expected: the preview is still there, or you can choose the photo again. One memory is saved.

Failure: the app closes, or two memories are created.

## 9. Open and edit a memory

1. Open a saved memory and tap Edit.
2. Change the title, caption, date, and tags. Save.

Expected: the detail screen shows the new text and date. The photo is the same.

Failure: the old text remains, the photo changes, or the memory disappears.

## 10. Move a memory between albums

1. Create two albums.
2. Edit a memory and choose the other album. Save.
3. Open both albums.

Expected: the memory is only in the newly chosen album.

Failure: it stays in the old album, appears in both, or loses its photo.

## 11. Delete an album and keep the photos

1. Put a memory in an album.
2. Delete the album and choose Keep photos.

Expected: the album is gone. The memory remains under Uncategorised.

Failure: the photo is deleted, or the album remains.

## 12. Delete a memory

1. Delete one memory and confirm.
2. Look through the timeline and albums.

Expected: that memory is gone. Other memories remain.

Failure: it remains, or other photos disappear. The app does not show a way to confirm the private file itself was removed.

## 13. Open a memory whose file is missing

This needs a memory whose copied file was removed by clearing only that file, which a normal screen cannot do. Skip this unless you have a debug tool.

Expected: the screen says the photo is unavailable and the app stays open.

Failure: the app closes.

## 14. Create and edit an annual date

1. Add a date, choose Every year, and save.
2. Edit the title and save again.

Expected: the detail screen shows the new title and Every year. The countdown is zero or positive.

Failure: the title does not change, or the countdown is negative.

## 15. February 29

1. Create a yearly date on 29 February, using a leap year if the date field requires one.
2. If the phone date can be set safely, look at it during a non-leap year. Otherwise check the date detail after creation.

Expected: the app accepts 29 February and does not crash. In a non-leap year the next date is 28 February.

Failure: the app rejects a real 29 February or closes.

## 16. Notification permission

1. On a date, choose a reminder.
2. When asked, read the explanation, then refuse permission.
3. Edit the date again, choose a reminder, and allow permission.

Expected: refusing leaves the reminder off. Allowing lets you save a reminder. The app does not ask at launch.

Failure: the app asks before you choose a reminder, or it says a reminder is on after you refused.

## 17. Reminder scheduling and cancellation

1. Save a future date with a same-day reminder.
2. Edit it to a week before.
3. Delete the date.

Expected: only one reminder is planned. Deleting the date removes it. The notification, when it appears, shows the title and date only, not the description or a photo. It may arrive after 09:00.

Failure: two notifications appear, a deleted date still notifies, or the notification shows the description or a photo.

## 18. Dark mode and large text

1. Turn on dark mode and the largest system text.
2. Open the timeline, a photo, an album, and a date.

Expected: text remains readable and buttons can be tapped. The photo is not stretched out of view.

Failure: text is cut off, buttons cannot be tapped, or the photo covers the actions.

## 19. Upgrade an existing install

Use a phone that already has the older app with a saved memory, if you have one. Install this build over it without clearing storage.

Expected: the old memory, its caption, and special dates are still there. Prayer times, Tasbih, Quran, cycle, and companion data are still there.

Failure: old memories or other records are missing, or the app cannot open its database.
