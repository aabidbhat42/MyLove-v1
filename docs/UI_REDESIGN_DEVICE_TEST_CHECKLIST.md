# Device checklist

Install `app-debug` from the latest green CI run for this branch, not from an older download. The photos from 30 December 2026 still show the previous build. Do not treat a green CI run as these checks. None of them were done on a phone in the session that wrote this file.

## Prayer

- [ ] Permission denied shows the permission sentence, not the old generic sentence.
- [ ] Location services off shows the services sentence.
- [ ] Permission granted and location on eventually shows six times without restarting the app.
- [ ] “Try location again” asks for a new fix.
- [ ] Saved latitude and longitude work with the device switch off.
- [ ] Saved coordinates are used if the switch is on but the phone returns no fix, and the source line says so.
- [ ] Changing Hanafi / Shafi'i changes Asr only. The method you pick stays after restart.
- [ ] The mosque-timetable disclaimer is still visible.

## Cycle

- [ ] Select a date other than today and log a start. The history uses that date.
- [ ] A second start while one period is open is refused, with a message.
- [ ] Log end before the start is refused.
- [ ] Log end on today shows the “still a period day” message and still shows “On a period”.
- [ ] Delete asks first and removes only that period.
- [ ] With one cycle, averages stay as sentences, not dashes.
- [ ] Home cycle text matches the cycle screen after a log and after restart.
- [ ] Fertile text does not read like contraception advice.

## Theme and navigation

- [ ] Light, dark, and system each change the app and survive restart.
- [ ] Home actions open Cycle, Prayer, Tasbih, Quran, Memories, and Sleep.
- [ ] Bottom navigation does not cover the last buttons.
- [ ] Arabic Quran text is still readable right to left.

## On-device model

- [ ] Settings shows Qwen2.5 0.5B, about 522 MB, and does not ask for a token first.
- [ ] Wi-Fi only blocks a mobile-data download until you turn that switch off.
- [ ] Progress moves, pause resumes, and a finished file survives restart.
- [ ] After download, airplane mode still produces a companion reply for an ordinary English sentence.
- [ ] The reply does not require a network call. Remote AI stays off.
- [ ] Delete removes the file. Download works again afterwards.
- [ ] A phone that cannot load the model shows an error and does not crash.
- [ ] Quran, hadith, and dua questions still come from the local libraries, not from the model.
