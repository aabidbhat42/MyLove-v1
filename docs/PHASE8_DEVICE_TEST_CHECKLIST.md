# Phase 8 phone checklist

None of these checks have been done. They include the Phase 7 companion checks, which are still required and are written out in `docs/PHASE7_DEVICE_TEST_CHECKLIST.md`. Do not mark a box here because CI passed.

Use the latest debug APK from `rebuild/mylove-v1` after the Phase 8 audit commit. Reply with the check number, Pass or Fail, and one sentence. Do not send the Hugging Face token, a private note, a caption, or a photo.

If an older MyLove build is installed and Android refuses the update, uninstall it first. That deletes the data in the app.

## Install and navigation

### 1. Fresh install

Action: Install the debug APK on a phone that does not already have the app. Open it.

Expected: Home opens. No crash, no login, no notification prompt at launch.

Failure: A crash, a login wall, or a permission prompt before you do anything.

Evidence: The first screen name.

### 2. Sections

Action: Open Home, Islam, Cycle, Memories, Settings, and Companion. Use the system back gesture from a detail screen.

Expected: Each section opens. Back returns to the previous screen, not to a blank page.

Failure: A dead tab, a crash, or a back press that leaves the app on a stuck screen.

Evidence: Any tab that did not open.

### 3. Empty data

Action: Before logging anything, open Cycle, Sleep, Memories, and Companion.

Expected: Each screen explains that nothing is saved yet. None of them crash.

Failure: A crash or a fake record.

Evidence: The empty sentence on Cycle.

## Cycle

### 4. Period

Action: Start a period, end it on a later day, then edit and delete that entry after reading the confirmation.

Expected: The calendar and Home cycle card follow the change. Delete asks first. Predictions are described as estimates.

Failure: A duplicate period, a crash at a month boundary, or wording that sounds like a diagnosis or contraception.

Evidence: Whether Home updated after delete.

## Islam

### 5. Prayer

Action: Enter coordinates you know, then change the method and switch Asr between Hanafi and Shafi. Deny location if you try the device-location control.

Expected: Times change when the method or Asr setting changes. Denied location leaves manual entry usable. The screen calls the times estimates.

Failure: Asr silently stays on the other setting, or the screen crashes with no location.

Evidence: Whether the two Asr times differed.

### 6. Tasbih

Action: Count, undo the last tap, set a target, reset only after confirmation, leave the app, and return.

Expected: The count survives. Undo removes one. Cancel on reset changes nothing.

Failure: A double count from one tap, or a reset with no confirmation.

Evidence: The count after you return.

### 7. Quran offline

Action: Turn the radio off. Open a surah, an ayah, search, a bookmark, and the last-read position.

Expected: Arabic and English match the bundled text. The screen still works offline. Credit mentions Tanzil and Talal Itani where the reader already shows it.

Failure: Missing ayahs, English pasted into the Arabic line, or a network error for text that is already on the phone.

Evidence: The surah you opened.

### 8. English audio

Action: Turn the radio on. Play an English ayah, pause, resume, and use the notification controls. Then turn the radio off and play a cached ayah if one exists.

Expected: The audio is labelled as the English translation, not as Arabic recitation. Pause holds the place. A failure says playback failed rather than spinning forever.

Failure: The notification calls it Arabic recitation, or the service keeps a broken notification after you leave.

Evidence: The notification title.

### 9. Hadith and dua offline

Action: Radio off. Open one hadith by id and one dua. Compare them with the companion answers for the same id and for Quran 2:201.

Expected: Arabic, English, grade, and reference match. A missing item says it was not found.

Failure: A grade the Hadith screen does not show, or a new dua.

Evidence: The id you compared.

## Memories

### 10. Import

Action: Add one JPEG and, if you can, one PNG. Then try a file that is not a picture.

Expected: The pictures appear from app storage. The other file is refused. The system gallery copy remains.

Failure: A crash, or the only copy being the gallery original with no app copy.

Evidence: Whether the photo is still visible in airplane mode.

### 11. Album and delete

Action: Create an album, rename it, set a cover, favourite a photo, delete one photo after confirmation, and delete an album only if the screen asks first.

Expected: Delete removes that item. Other memories stay. Cancel deletes nothing.

Failure: A delete that also removes an unrelated memory, or no confirmation.

Evidence: Whether the other photo remained.

### 12. Special date

Action: Add a one-time date and an annual date. Turn the reminder on only after the notification explanation. Then disable it.

Expected: The date shows on Home when that card is enabled. Disabling cancels the reminder. The notification does not contain a private note.

Failure: A prompt at launch, or a notification that includes a caption or note.

Evidence: Whether Home showed the date.

## Sleep and reminders

### 13. Sleep

Action: Start sleep, leave the app, return, then wake. Edit that night. Try to start a second night while one is open.

Expected: One open night. Wake fills the end time. The summary does not say the night was enough or not enough.

Failure: Two open nights, or a crash after restart.

Evidence: Whether the open night was still there.

### 14. Reminders

Action: Turn one reminder on. Read the notification explanation before allowing notifications. Set quiet hours across midnight. Deny notifications on a second reminder.

Expected: The first reminder can be scheduled. The denied one stays off and the screen says notifications are off. The app does not promise an exact minute.

Failure: A reminder that turns on with no explanation, or a notification that shows a sleep note or cycle detail.

Evidence: The sentence shown when permission is denied.

## Companion

Do checks 1–20 in `docs/PHASE7_DEVICE_TEST_CHECKLIST.md` on this same build. Those results close Phase 7's phone gate. They are not repeated here so the two lists cannot drift.

### 15. Phase 7 list

Action: Complete that checklist and report each number.

Expected: The results match that file. Any failure is quoted from the screen, without the token.

Failure: Skipping it and treating CI as a phone pass.

Evidence: The twenty results.

## Appearance and survival

### 16. Dark mode and large text

Action: System dark mode and the largest text size you can still use. Visit Home, Islam, Cycle, Memories, Settings, and Companion.

Expected: Actions stay readable and tappable. Text is not hidden behind the navigation bar.

Failure: White on white, or a button that cannot be reached.

Evidence: The worst screen, if any.

### 17. Restart

Action: Save one period, one memory, one sleep row, one tasbih count, and one companion message. Force-stop the app from system settings and open it again.

Expected: Those items are still there. Companion messages are not mixed into Memories.

Failure: An empty database, or a crash on open.

Evidence: Which item was missing, if any.

### 18. Upgrade

Action: Only if you already have an older debug build signed with the same key. Install this APK over it.

Expected: Old periods, memories, and the transcript remain.

Failure: A signature mismatch. That is expected for a GitHub debug APK from another runner. Do not clear data to force it and then call the upgrade passed.

Evidence: Whether Android allowed the update.

## Not a phone check

CI does not prove any line above. An unsigned release APK is not the file to install for these checks.
