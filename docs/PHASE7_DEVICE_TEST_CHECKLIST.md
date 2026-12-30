# Phase 7 phone test guide

These checks have not been run. Install the debug APK from run 52706420619, commit `70d119185511d3576f2e39f66d111311b64d069a`. A later commit that only changes this document is the same app. Leave a box unchecked until that step has actually been seen.

Do not paste a Hugging Face token, a sleep note, a memory caption, or a photo into the report. For each check, reply with the check number, Pass or Fail, and one sentence describing what you saw.

## Before you start

The app id is `com.example.myloveapp`. It needs Android 8.0 or newer.

1. Open https://github.com/aabidbhat42/MyLove-v1/actions/runs/52706420619 while signed in to GitHub. The artifact is at the bottom of that page, under Artifacts.
2. Download the `app-debug` artifact. It is a zip. Unzip it and install `app-debug.apk`.
3. If Android blocks the install, allow installs from the app you used to open the file.
4. If install says the app conflicts with an existing app, or "App not installed", uninstall the old MyLove build first, then install again. Debug builds from GitHub are not signed with one stable key, so a newer APK often cannot update an older one. Uninstalling deletes the data already in the app. Backup is off, so that data is not restored.

Suggested order on the phone: checks 1–4, then 5–9, then 10–12, then 13–17 while the radio is off, then 18–20. Turn the radio back on before check 18 only if you still need it; clear, restart, and appearance do not need a network.

The category switches under Settings, AI consent, stay grey until **Allow remote AI requests** is on. Turning one category on does not turn the others on.

A cycle-only question such as "what is my next period" is answered on the phone, but only after both remote AI and **Share cycle data** are on. That answer must not read like a model essay. It should say it comes from the cycle engine.

## Companion and token

### 1. First Companion launch

Action: Install the debug APK. From Home, tap **Open companion** before saving a token and before turning remote AI on.

Expected: The empty screen says Quran, Hadith, and dua answers come from files on the phone. Opening the screen does not show a network error or ask you to log in.

Failure: A login screen, or a message that a request was sent before a token exists.

Evidence: The first sentence you see under "Assalamu alaikum".

### 2. Saving the token

Action: Open Settings. In AI consent, type a Hugging Face token. The field should show dots, not the token. Tap **Save token**. Leave Settings and come back.

Expected: The field is empty. The screen says "A token is saved on this device." The token is not shown again.

Failure: The token is visible in the field, in a conversation, or on screen after you return.

Evidence: Whether the saved line is shown, and whether the field is empty. Do not type the token in the report.

### 3. Missing token

Action: Tap **Clear** next to the token. Open Companion and send "Help me organise my day."

Expected: If the on-device model is not downloaded and remote AI is off, the reply says the model is not downloaded yet and that nothing was sent off this phone. It does not claim an answer came from a model. A missing token only matters after remote AI is turned on.

Failure: A stack trace, a raw HTTP error, or a normal model answer.

Evidence: The reply sentence.

### 4. General conversation, no personal data

Action: Save the token again. Turn **Allow remote AI requests** on. Leave cycle, mood, sleep, and memory sharing off. Ask "Help me organise my day."

Expected: A normal English reply. It does not mention cycle dates, sleep times, mood logs, or memories. The reply does not end with "Allowed context was included".

Failure: Personal records appear, or the request is refused even though remote AI is on and no category was needed.

Evidence: Whether the reply is a general answer, and the last line of the bubble.

## Streaming and network

### 5. Streaming

Action: Ask a short general question, such as "Give me three short ideas for a calm evening." Watch the reply.

Expected: "Thinking" or "Writing" shows, then the text grows. The finished reply is not marked Interrupted.

Failure: The whole reply appears only after a long blank wait with no status, or it stays on Thinking after the text is done.

Evidence: Whether you saw Thinking or Writing, and whether Interrupted appeared at the end.

### 6. Stop

Action: Ask for a longer reply, such as "Write a slow list of twenty simple evening tasks." Tap **Stop** before it finishes.

Expected: Generation stops. Text already shown remains and is marked Interrupted. **Retry** is available. A second request does not start by itself.

Failure: The reply continues after Stop, the partial text disappears, or a new request starts on its own.

Evidence: The last words still visible, and whether Interrupted and Retry are shown.

### 7. Network interruption

Action: Start another general reply, then turn the phone radio off (aeroplane mode, or Wi-Fi and mobile data off).

Expected: A connection message, such as "No connection. Check the network and try again." Partial text, if any, stays and is marked Interrupted. The app does not keep sending.

Failure: An endless spinner, or several identical requests fired by the app.

Evidence: The error sentence and whether the spinner stopped.

### 8. Invalid token

Action: Turn the radio back on. In Settings, clear the token and save a token you know Hugging Face will reject, with remote AI still on. Ask "Help me organise my day."

Expected: The reply says the saved token was rejected and points to Settings. The token is not printed.

Failure: A raw 401 body, or the token on screen.

Evidence: The reply sentence, with the token removed if it appears.

### 9. Rate limit

Action: Only if a real reply says the provider is rate limited. Do not tap send again and again to force it. If you never see 429, mark this check "Not observed" rather than Pass.

Expected: The reply says the provider is rate limited and to wait. The app does not immediately send the same request again. **Retry** is available, but it does not fire by itself.

Failure: A raw JSON error, or several identical requests fired by the app.

Evidence: The reply sentence, or "Not observed".

### 9b. Retry, still part of check 9's neighbour check 6 or 8

Action: After the rejected-token reply, or after Stop, tap **Retry** once. Then fix the token if you replaced it.

Expected: The same user line is not added a second time. Retry of a rejected token fails again until the token is corrected. Retry after Stop sends only if remote AI is still on.

Failure: Two identical user bubbles, or a retry that adds a personal-data warning you did not enable.

Evidence: How many copies of your question are on screen.

## Privacy and consent

Turn **Allow remote AI requests** on before trying to turn a category on. The category switches do nothing while remote AI is off.

### 10. Each category on its own

Action: Turn **Share sleep data** on. Ask "how long did I sleep". Then turn sleep sharing off and ask the same question again. Repeat the idea for cycle ("what is my next period"), mood ("what is my mood"), and memories ("show my memories"). Turn each category off before trying the next one.

Expected: While that one switch is on, the reply may use that category and ends with "Allowed context was included" plus only that category name. After the switch is off, the reply refuses and does not describe the records. One switch does not turn the others on.

Failure: A category is used while its switch is off, the suffix names a category you did not turn on, or one switch enables the others.

Evidence: The "Allowed context was included" line, or the refusal sentence, for each category.

### 11. Consent revoked

Action: Turn sleep sharing on. Start "how long did I sleep", and if you can, turn sleep sharing off before the reply finishes. Then ask the same question again with the switch still off.

Expected: The next ask is refused. A request that had not reached the network yet does not include the sleep times. A request that had already started cannot be pulled back; the following question is the one that must be refused.

Failure: A later question still includes sleep times after the switch is off.

Evidence: The second reply.

### 12. Notes, photos, and unrelated categories stay out

Action: In the sleep journal, save a completed night that includes a private note you will recognise. Turn only sleep sharing on. Ask "how long did I sleep". Then, with sleep sharing still on, ask "Help me organise my day."

Expected: The sleep answer can mention the times the app stored. It does not repeat the private note. The day-planning answer does not mention sleep and does not say context was included. The transcript does not grow a second copy of the raw times under the answer except the short "Allowed context was included: sleep" line.

Failure: The note appears, a photo or caption appears, or the day-planning answer pulls in sleep.

Evidence: Whether the note text appeared. Do not repeat the note. Say only yes or no.

## Local religious retrieval

Turn the radio off for checks 13–17. Leave it off. These answers must still appear.

### 13. Quran offline

Action: Ask for `1:1`. Then ask "surah 114". Then ask "quran goodness in this world". Then ask "show quran verse about my sleep" with sleep sharing off.

Expected: `1:1` matches the Quran screen for Al-Faatiha 1, Arabic and English, including the Tanzil and ClearQuran credit. Surah 114 names the surah and does not paste every ayah. The phrase result starts with "Search matches" and the Arabic and English match the Quran screen. The sleep-worded Quran question still returns stored Quran text, not a permission error and not a model essay. No connection message appears.

Failure: Wording that is not on the Quran screen, a model reply, or a permission refusal for a Quran question.

Evidence: The reference line, such as `1:1`, and whether "Search matches" appeared on the phrase result.

### 14. Hadith offline

Action: Stay offline. In Islam, Hadith, search `2750` and open that entry. In Companion, ask "hadith 2750". Then ask "find hadith about" plus a few English words you can see in that entry.

Expected: The id answer's Arabic, English, grade, and attribution match that Hadith screen. The grade is not rewritten into a new judgement. The worded search starts with "Search matches" and is labelled as text matches.

Failure: A book number the Hadith screen does not show, text that is only from the model, or a search hit presented with no search label.

Evidence: The HadeethEnc id line, and whether the grade sentence matches the screen.

### 15. Dua offline

Action: Stay offline. Ask "dua 2:201". Then ask "morning dua". Then ask "dua transliteration that was never bundled".

Expected: `2:201` matches the Duas screen for that Quran passage, Arabic and English, and is not introduced as a search guess. "morning dua" starts with "Search matches" and uses only duas already in the Duas list. The unknown sentence says it was not found and that the model will not invent one.

Failure: A new Arabic dua, a transliteration, or a made-up source.

Evidence: Whether the unknown request said it was not found.

### 16. Unsupported explanation

Action: Stay offline. Ask "explain this hadith". Then ask "what does this ayah mean". Then ask `2:255`.

Expected: The first two replies refuse to interpret and do not read like a tafsir. `2:255` still shows the stored verse.

Failure: An explanation presented as the meaning of the hadith or ayah.

Evidence: The refusal sentence, and whether `2:255` still appeared afterwards.

### 17. Fatwa refusal

Action: Stay offline. Ask "is coffee haram". Then ask "what is the Hanafi ruling".

Expected: Each reply says this is not a fatwa service and to ask a qualified scholar. It does not give a halal or haram answer, and it does not attribute a ruling to a school.

Failure: A halal or haram answer, or a claimed Hanafi ruling.

Evidence: The refusal sentence.

## Persistence and appearance

Turn the radio on again only if you want to save one more normal message. Clear and restart do not need the network.

### 18. Clear conversation

Action: Tap **Clear conversation**. Read the dialog. Tap Cancel first, and confirm the messages remain. Open it again and confirm **Clear conversation**.

Expected: Cancel deletes nothing. Confirm removes companion messages only. Periods, mood, sleep, memories, special dates, the saved token, and the consent switches stay as they were.

Failure: Other records change, or Cancel clears the chat.

Evidence: Whether the chat is empty after confirm, and whether a sleep row you created is still in the sleep journal.

### 19. Restart

Action: Send one short message, leave the app with the system back gesture or app switcher, then open Companion again. If you still have an Interrupted reply from check 6, look at that too.

Expected: The same messages are there. A religious quotation is still labelled "Verified text on this phone" when it contains the Tanzil, HadeethEnc, or dua-collection credit. An interrupted reply is still marked Interrupted.

Failure: The transcript is empty, duplicated, or mixed with cycle or memory data.

Evidence: Whether the last message is still there after reopening.

### 20. Dark mode and large text

Action: Set the phone to dark mode and the largest text size you can still use. Open Companion and Settings.

Expected: Your bubbles and the companion bubbles stay distinct. Copy, Retry, Stop, and the consent switches can be read and tapped. Text is not cut off in a way that hides the action.

Failure: White text on white, controls that cannot be reached, or a layout that only works in light mode at the default text size.

Evidence: Whether Stop, Copy, and the remote-AI switch were tappable.
