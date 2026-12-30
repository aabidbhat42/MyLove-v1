# Release readiness

This is not a release. Nothing has been uploaded to Google Play or another store.

Install the debug APK for phone testing. The release artifact, once CI uploads it, is unsigned and is only a compile check.

## Identity

| Field | Current value | Ready? |
|---|---|---|
| Name | MyLove | Yes for a private build |
| Application id | `com.example.myloveapp` | No for Play. Changing it later will not update the debug install. |
| versionCode | 1 | Fine for a first signed build. Increase it before any later upload. |
| versionName | 1.0.0 | Fine until you decide otherwise. |
| minSdk | 26 (Android 8.0) | Documented. Not retested on an Android 8 phone. |
| targetSdk / compileSdk | 35 | Below the Play rule for a new app as of 31 August 2026. See Phase 8 progress. |
| Minify | Off | No shrink or obfuscation test. |

## Build artifacts

Debug:

- Workflow step `Build debug APK`
- Artifact name `app-debug`
- File inside the zip: `app-debug.apk`
- Signed with the GitHub runner's debug key, which is not stable. A newer debug APK often cannot update an older one. Uninstalling deletes local data. Backup is off.

Release:

- Latest green release build: https://github.com/aabidbhat42/MyLove-v1/actions/runs/52713249630
- Artifact name `app-release-unsigned`
- File: `app-release-unsigned.apk`
- `SIGNED=no`
- SHA-256 for that run: `ebff738d4ad73f8e4ccd360ba0927174b8f17be81cf9cba321da67e8e861cd7b`
- An earlier green run, 52710079865, hashed to `909115b3a3470c846f5ed7bba3ffbd6dc2401ae13d506cb823f0e9dcb6ac1f09`. Rebuilds change the hash.
- This file is not a distributable release. Install `app-debug` from the same run for phone checks.

## Signing process

Do not paste passwords or keystore files into chat, commits, or Gradle.

On a computer you control:

```
keytool -genkeypair -v -keystore mylove-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias mylove
```

Keep `mylove-release.jks` outside the repository. For a later CI signing job, the secrets would be the base64 keystore, the store password, the key alias, and the key password. That job does not exist yet.

A debug key must not become the Play identity.

## Play blockers

- Phone verification is not done.
- targetSdk 35 does not meet the current new-app Play target of API 36.
- Application id is a sample id.
- No signing identity.
- Lint does not fail the workflow.
- English audio is downloaded under CC BY-ND. Arabic recitation is not licensed and is not in the app.
- EXIF may remain inside private photos.
- Profile, export, and encrypted backup still say "coming soon".

## Privacy statement you can stand behind

The app is local-first. There is no account and no analytics SDK. Android backup is off. Remote AI is off until you turn it on and save a token. Cycle, mood, sleep, and memory text are not sent unless that category is also on. Photos are not sent to the model. Quran, Hadith, and dua replies are read from files on the phone. Prayer times are calculated estimates. Cycle predictions are estimates, not medical advice or contraception. Reminders use WorkManager and can be late. The app is not a scholar, a doctor, or a therapist.

## User guide

1. Install the debug APK. Android 8.0 or newer. Allow the installer if Android asks.
2. Home shows prayer, cycle, sleep, the next reminder, and shortcuts when that data exists. Hide a card from its own settings if you do not want it.
3. Prayer: pick a calculation method and Hanafi or Shafi Asr yourself. Enter latitude and longitude, or allow approximate location. The screen should say the times are estimates.
4. Tasbih: tap the counter, set a target, undo, and reset only after confirmation.
5. Quran: read Arabic from Tanzil and English from Talal Itani. Bookmarks and last position stay on the phone. English audio is not Arabic recitation.
6. Hadith and duas: compare the companion answer with the same screen in Islam. Grades are quoted, not rewritten.
7. Cycle: log periods in the Cycle tab. Estimates come from the cycle engine.
8. Memories: the system picker copies a JPEG, PNG, or WebP into the app. Deleting a memory does not delete the photo from the system gallery. A photo may still contain its original location inside the file.
9. Sleep: one open night at a time. Notes stay out of notifications and out of the model unless you ask about sleep and sleep sharing is on. Even then, the note text is not included.
10. Reminders start off. Turning one on explains notifications first. Quiet hours can cross midnight. Delivery is not exact.
11. Companion: Settings, AI consent. Save a token. Leave the category switches off until you want that category sent. Clear conversation deletes the transcript only.
12. There is no cloud copy. Uninstalling, or a failed update that forces an uninstall, deletes what is on the phone.
