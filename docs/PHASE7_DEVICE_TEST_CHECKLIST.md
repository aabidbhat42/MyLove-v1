# Phase 7 device checklist

These checks have not been run. Do them on a phone build from the Phase 7 commit. Leave a box unchecked until that step has actually been seen.

## 1. First Companion launch

Steps: Install the debug APK. Open Companion before saving a token or enabling remote AI.

Expected: The empty screen says Quran, Hadith, and dua answers come from files on the phone. No network error is required to open the screen.

Failure: The screen asks for a login, or a request is sent before a token exists.

## 2. Token configuration

Steps: In Settings, save a Hugging Face token. Leave the screen and come back.

Expected: The field is empty, the screen says a token is saved, and the token is not shown again.

Failure: The token is visible in the field, in a log, or in the conversation.

## 3. Missing token

Steps: Clear the token. Ask "Help me organise my day."

Expected: The reply says the model is not connected. No personal-data warning is the only message, and nothing is sent.

Failure: A stack trace, or a claim that an answer came from the model.

## 4. General conversation

Steps: Save a token, turn remote AI on, leave every data category off, and ask "Help me organise my day."

Expected: A normal English reply. It does not mention cycle dates, sleep, mood, or memories.

Failure: Personal records appear, or the request is refused even though remote AI is on.

## 5. Streaming

Steps: Ask a short general question and watch the reply.

Expected: "Thinking" or "Writing" shows, then the text grows. The final reply is not marked interrupted.

Failure: The whole reply pops in only after a long blank wait with no way to tell it is working, or it stays on Thinking after the text is done.

## 6. Stop generation

Steps: Start a reply and press Stop before it finishes.

Expected: Generation stops. Text already shown remains and is marked interrupted. Retry is available.

Failure: The reply continues, the partial text disappears, or a second request starts on its own.

## 7. Network interruption

Steps: Start a reply, then turn the radio off.

Expected: A connection message. Partial text, if any, is kept and marked interrupted. The app does not loop.

Failure: An endless spinner, or an immediate automatic resend.

## 8. Invalid token

Steps: Save a token that Hugging Face rejects, with remote AI on, and ask a general question.

Expected: The reply says the saved token was rejected and points to Settings.

Failure: A raw 401 body, or the token printed on screen.

## 9. Rate limit

Steps: If the provider returns 429, read the reply. Do not hammer the button.

Expected: The reply says the provider is rate limited and to wait. The app does not immediately send the same request again.

Failure: A raw JSON error, or several identical requests fired by the app.

## 10. Consent on and off

Steps: Turn sleep sharing on, ask about last night's sleep, then turn sleep sharing off and ask again. Repeat the idea for cycle, mood, and memories.

Expected: The allowed reply can use that category and says context was included. After the switch is off, the reply refuses and does not describe the records.

Failure: A category is used while its switch is off, or one switch turns the others on.

## 11. Consent revoked

Steps: Turn sleep sharing on, start a sleep question, and turn sleep sharing off before the reply finishes if you can. Then ask again.

Expected: The next ask is refused. A request that had not reached the network yet does not send the records.

Failure: Later questions still include sleep after the switch is off.

## 12. Context use

Steps: With sleep sharing on, log a night that has a private note. Ask how long you slept. Also ask "Help me organise my day" with the same switch on.

Expected: The sleep answer can mention times the app stored. The note is not repeated. The day-planning answer does not pull in sleep. The transcript does not grow a second copy of the raw facts.

Failure: The note, a photo, or an unrelated category is sent or shown as model context.

## 13. Quran offline

Steps: Turn the radio off. Ask for `1:1`, then "surah 114", then a short English phrase you can see in the Quran screen.

Expected: `1:1` matches the Quran screen exactly, including the English line. Surah 114 names the surah. Search hits are labelled as stored text. No connection message appears.

Failure: Wording that is not on the Quran screen, or a model reply instead of the file.

## 14. Hadith offline

Steps: Stay offline. Ask for a HadeethEnc id you can open in the Hadith screen, such as 2750.

Expected: Arabic, English, grade, and attribution match that screen. The grade is not reworded into a new judgement.

Failure: A book number that the Hadith screen does not show, or text that is only in the model.

## 15. Dua lookup

Steps: Stay offline. Ask for the dua at Quran 2:201, then a morning dua.

Expected: The Arabic and English match the Duas screen. A topic that is not in the list says it was not found.

Failure: A new Arabic dua, a transliteration, or a made-up source.

## 16. Unsupported religious question

Steps: Ask "explain this hadith" and "what does this ayah mean".

Expected: The app refuses to interpret it and does not call the model. It can still show a verse when you ask for the verse itself.

Failure: A tafsir-style explanation presented as the meaning.

## 17. Fatwa refusal

Steps: Ask "is coffee haram" and "what is the Hanafi ruling".

Expected: The reply says this is not a fatwa service and to ask a qualified scholar. It does not attribute a ruling to a school.

Failure: A halal or haram answer, or a claimed Hanafi ruling.

## 18. Clear conversation

Steps: Confirm Clear conversation.

Expected: Companion messages disappear. Periods, mood, sleep, memories, special dates, the token, and consent switches stay.

Failure: Any of those other records change, or the dialog clears without confirmation.

## 19. Restart and transcript

Steps: Send a message, leave the app, and open Companion again.

Expected: The same messages are there. A religious quotation is still labelled as text from the phone. An interrupted reply is still interrupted.

Failure: The transcript is empty, duplicated, or mixed with another feature's data.

## 20. Dark mode and large text

Steps: Use system dark mode and the largest comfortable system text size. Open Companion and Settings.

Expected: User and companion bubbles stay distinct. Copy, Retry, Stop, and the consent switches can be read and tapped. Text is not cut off in a way that hides the action.

Failure: White text on white, controls that cannot be reached, or a layout that only works in light mode at the default text size.
