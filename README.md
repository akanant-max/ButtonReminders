# Button Reminders

A bare-bones Android app (plain Java, no extra libraries).

- The home screen shows wrench-style buttons: a round emoji head with a rounded name bar attached.
- Tap a button to open its page of numbered steps.
- **+ New button** lets you make your own: emoji, name, and instructions (one step per line, numbered automatically).
- **Randomizer** (per button): the page shows one random step instead of the whole list. Optionally offer a
  **See all steps** button, and use **Another random step** to reroll.
- Each button can optionally have a reminder notification:
  - **Timer**: fires once, N minutes from when you save.
  - **Weekly schedule**: pick days of the week and a time; repeats every week.
- Tapping the notification opens that button's page. With the randomizer on, the notification shows a random step.
- Calm sage/teal theme with a soft hills backdrop; follows your phone's light/dark mode automatically.
- Reminders survive reboots.

Requires Android 8.0 (API 26) or newer.

## Get the APK (pick one)

### A. GitHub (no installs)
1. Create a new GitHub repository and upload everything in this folder: **Add file > Upload files**, then drag in the *contents* of the folder (not a zip), including `gradlew`, the `gradle` folder, `app/` (with `debug.keystore`) and the hidden `.github` folder.
   - If `.github/workflows/build.yml` didn't upload (hidden folders sometimes get skipped), use **Add file > Create new file**, type `.github/workflows/build.yml` as the name, and paste the file's contents.
2. Open the **Actions** tab and wait for "Build APK" to finish (a few minutes).
3. Download the APK from the repo's **Releases** page (the "Latest build" release), straight on your phone. It is also under the finished run's Artifacts as **ButtonReminders-apk**.
4. Every later push rebuilds it. The APK is always signed with the same key, so a newer APK installs over the old one with your buttons intact.

### B. Android Studio
1. Open this folder in Android Studio and let it sync.
2. **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
3. The APK lands in `app/build/outputs/apk/debug/app-debug.apk`.

### C. Command line (needs JDK 17 and the Android SDK)
```
./gradlew assembleDebug
```

## Installing on your phone
Copy `app-debug.apk` to the phone, open it, and allow "install unknown apps" when asked.

## Notes
- On Android 13+ the app asks for notification permission on first launch. Say yes, or no reminders will show.
- On Android 12+ exact alarms may need a one-time permission. If the app shows an "allow exact alarms" button on the home screen, tap it; otherwise reminders can arrive a few minutes late.
- Some phone brands (Xiaomi, Oppo, Vivo, Samsung) kill background apps aggressively. If a reminder doesn't fire, set the app's battery usage to "Unrestricted".
