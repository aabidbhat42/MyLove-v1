# Prayer location fix

## What was wrong

The prayer screen showed one sentence for every failure: “Location is unavailable. Allow location…”

The installed build only asked `LocationManager.getLastKnownLocation` for coarse location. A phone can grant permission and still have no cached fix. That null result was treated the same as a denied permission, so the switch stayed on and the times never appeared. Manual latitude and longitude were ignored while the device-location switch was on.

## What changed

- The manifest requests both approximate and precise location.
- `DeviceLocationReader.resolve()` checks permission, then whether any provider is enabled, then last-known, then a one-shot fix with a 12 second timeout. On Android 11 and later that one-shot uses `LocationManager.getCurrentLocation`. Older versions use `requestLocationUpdates` and implement every `LocationListener` method so older phones do not crash. Passive location is used only as a cached fix, because it does not produce a new one.
- A granted permission with no fix is not stored as a permanent failure. “Try location again” calls `resolve()` again, including when the app resumes.
- Saved coordinates are used when the phone has no fix, and the screen says which source was used: “This phone” or “Saved coordinates…”.
- Latitude must be between -90 and 90, longitude between -180 and 180. Invalid numbers are rejected. Nothing is invented.
- Hanafi or Shafi'i and the calculation method are unchanged unless the user changes them. The mosque-timetable disclaimer stays.

## Not claimed

This was not exercised on a phone in this session. The checklist is in `docs/UI_REDESIGN_DEVICE_TEST_CHECKLIST.md`.
