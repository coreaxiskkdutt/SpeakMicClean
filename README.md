# SpeakMicClean

**Speaker cleaner and water eject for Android**
Version 1.0.0 · Android 8.0 and newer · Works completely offline

---

## Contents

1. [What is in this folder](#1-what-is-in-this-folder)
2. [What the app does](#2-what-the-app-does)
3. [How to install the app](#3-how-to-install-the-app)
4. [First launch](#4-first-launch)
5. [How to use the app](#5-how-to-use-the-app)
6. [The four cleaning modes](#6-the-four-cleaning-modes)
7. [Custom mode explained](#7-custom-mode-explained)
8. [While a cleaning cycle is running](#8-while-a-cleaning-cycle-is-running)
9. [The home-screen widget](#9-the-home-screen-widget)
10. [History, theme and language](#10-history-theme-and-language)
11. [Safety and precautions](#11-safety-and-precautions)
12. [Troubleshooting](#12-troubleshooting)
13. [Frequently asked questions](#13-frequently-asked-questions)
14. [Privacy](#14-privacy)
15. [Uninstalling and resetting](#15-uninstalling-and-resetting)
16. [For developers](#16-for-developers)
17. [Known limitations](#17-known-limitations)
18. [Credits](#18-credits)

---

## 1. What is in this folder?

This folder is deliberately minimal. It contains only the app, its source, and its documentation:

| Item | What it is |
|------|------------|
| `SpeakMicClean-v1.0.0.apk` | The finished app. Copy it to an Android phone and install it. |
| `Source/` | The complete, buildable Android Studio project. This is the code that produced the APK. |
| `README.md` | This guide. Written for anyone, no programming knowledge needed. |
| `TECHNICAL.md` | A deeper engineering guide: architecture, audio maths, data formats, build details. Optional reading for developers and curious users. |

There are no hidden extra files. Build caches, IDE settings and generated folders were deliberately removed. The source folder can be opened in Android Studio and rebuilt at any time.

---

## 2. What the app does

A phone speaker is a small mechanical part. Water, dust and lint can get trapped in the speaker grille and make sound muffled, crackly or quiet. SpeakMicClean plays carefully chosen tones through the speaker while vibrating the phone. The movement of the speaker cone helps push loose water droplets and dust out of the grille.

In plain terms:

- **Water Eject** plays a low 165 Hz tone for 30 seconds. This is the classic "water eject" frequency used to shake droplets out of a speaker.
- **Dust Clean** sweeps from 300 Hz to 800 Hz for 20 seconds with a gentle pulsing vibration to loosen dust.
- **Deep Clean** runs a longer 60-second programme that mixes low tones with a 200–2000 Hz sweep and stronger vibration.
- **Custom** gives you full control: choose the frequency, how long it runs, and how strong the vibration is.

The app raises your media volume to maximum while a cycle runs and restores your original volume afterwards. It shows a live countdown and plays a notification so the cycle can continue while you use other apps.

**What the app is not**

- It does **not** clean the microphone. Despite the name, all sound is played out of the speaker; no microphone recording is used.
- It is **not** a repair service. It helps with light water splashes and loose dust. It cannot fix a torn speaker, a corroded contact or hardware damage.
- It is **not** waterproofing. Never put your phone in water and never assume it is safe after a splash.

---

## 3. How to install the app

### Option A: copy the APK to the phone (easiest)

1. Connect the phone to a computer with a USB cable, or send the APK to yourself by email, cloud storage or a messaging app.
2. Copy `SpeakMicClean-v1.0.0.apk` to the phone (for example into the `Downloads` folder).
3. Open the phone's **Files** or **Downloads** app and tap the APK.
4. Android may warn that the file comes from an unknown source. Tap **Settings** on that prompt and allow **Install unknown apps** for the app you are using to open the file (Files, Chrome, etc.).
5. Tap **Install**, then **Open**.

On many phones the setting path is: **Settings → Apps → Special app access → Install unknown apps → (the app you use to browse files) → Allow**.

### Option B: install from a computer with ADB (for advanced users)

1. Install Android platform-tools on the computer.
2. Enable **Developer options** and **USB debugging** on the phone.
3. Connect the phone and check that it is detected:

```bat
adb devices
```

4. Install the APK:

```bat
adb install -r "SpeakMicClean-v1.0.0.apk"
```

`-r` means "replace an existing copy" and keeps your data.

### If the phone refuses to install

- **"App not installed"** usually means an older copy of SpeakMicClean was signed with a different key. Uninstall the old copy first, then install again.
- Make sure the phone runs **Android 8.0 or newer**. The app will not install on Android 7 or older.
- Free some storage space if the phone is full.

> The APK in this folder is a **debug build**. That means it is signed with Android's standard development key, which is fine for installing on your own devices and sharing with friends. It is not signed for publishing on Google Play. See [For developers](#16-for-developers) if you need a release build.

---

## 4. First launch

1. Tap the SpeakMicClean icon.
2. On Android 13 and newer, the app asks for permission to show notifications. **Allow it.** The notification shows the countdown while a cleaning cycle runs, and it lets the cycle keep running if you switch apps.
3. You will see the home screen: a large status card, a Start button, and four mode cards.
4. Turn the media volume up before your first cycle. The app will raise it for you, but some phones block volume changes while Do Not Disturb is on.

No account, sign-up or internet connection is needed at any point.

---

## 5. How to use the app

1. **Pick a mode.** Tap one of the four cards. Water Eject is selected by default.
2. **Read the description.** The status card shows the mode name and what it does.
3. **Position the phone.** Place it on a hard, flat surface with the speaker facing **down**. This lets gravity and the sound pressure work together. A table or desk works well; a bed absorbs the vibration.
4. **Tap Start.** The button shows the duration, for example `Start · 0:30`.
5. **Listen and wait.** You will hear the tone and feel the vibration. The timer ring counts down and the notification shows the time remaining.
6. **Let it finish, or tap Stop.** Everything stops automatically when the timer reaches zero. Tap **Stop** at any time if the sound becomes uncomfortable or distorted.
7. **Check the result.** Play a song or make a call. If the sound is still muffled, wait a while and try again later. Do not run many cycles back to back.

**Tips for the best result**

- Remove the phone case if it covers the speaker grille.
- Do not cover the speaker with your hand or a cloth.
- Keep the phone 20–30 cm away from your ears. The tone is intentionally loud.
- For a wet phone, dry the outside gently with a lint-free cloth first. Do not use a hair dryer or put the phone in rice.
- A cycle once every few days is enough for maintenance.

---

## 6. The four cleaning modes

| Mode | Sound | Vibration | Duration | Best for |
|------|-------|-----------|----------|----------|
| **Water Eject** | A steady 165 Hz low tone | Continuous | 30 seconds | A recent splash or damp speaker grille |
| **Dust Clean** | A sweep from 300 Hz up to 800 Hz | 100 ms pulses | 20 seconds | Light dust and pocket lint |
| **Deep Clean** | 165 Hz and 440 Hz tones mixed with a 200–2000 Hz sweep | Strong 500 ms pulses | 60 seconds | Regular maintenance, stubborn grime |
| **Custom** | One tone at the frequency you choose (100–2000 Hz) | Continuous, strength you choose | 10–120 seconds | Experimenting or following a manufacturer's advice |

What you will hear:

- **Water Eject** is a deep, buzzing hum.
- **Dust Clean** rises in pitch, like a small siren, and pulses.
- **Deep Clean** changes character several times: low hum, rising sweep, then a mix.
- **Custom** is a steady tone whose pitch depends on the frequency you set.

Lower frequencies move the speaker cone more and are better at shifting water. Higher frequencies are more useful for agitating fine dust. That is why the presets differ.

---

## 7. Custom mode explained

When you select **Custom**, three sliders appear. They are saved automatically, so the app remembers your last settings.

### Frequency (100–2000 Hz)

How fast the speaker cone moves back and forth, measured in hertz (Hz), or cycles per second.

- **100–300 Hz** — deep. Strong cone movement. Good starting point for water. The Water Eject preset uses 165 Hz.
- **300–1000 Hz** — middle. A good general-purpose range.
- **1000–2000 Hz** — high. A thinner, sharper tone. Useful for light dust but less effective at moving water.

### Duration (10–120 seconds)

How long one cycle runs. Shorter cycles (10–30 seconds) are safer for experimenting. Longer cycles (60–120 seconds) are for maintenance. Start short.

### Vibration intensity (10–100%)

How strongly the phone vibrates during the cycle.

- **10–30%** — gentle; good if vibration is uncomfortable.
- **50–70%** — balanced.
- **80–100%** — strong; useful for stubborn dust, but hold the phone or place it on a soft surface so it does not rattle across the table.

The app clamps every value to the safe range shown above, even if the saved value is somehow out of range.

---

## 8. While a cleaning cycle is running

- The large circular ring shows progress. The large number shows the time remaining.
- The **Stop** button is always available and stops the sound and vibration immediately.
- A notification titled **"Cleaning: <mode>"** shows the remaining time. It has a **Stop** action, so you can stop without reopening the app.
- The cycle keeps running if you switch to another app or lock the screen, because it runs in a foreground service. Android shows this as an ongoing notification.
- The mode cards are disabled during a cycle; you cannot accidentally change modes halfway through.
- When the cycle finishes, the volume returns to its previous level and the session is saved to history.

If you leave the app during a cycle, you can reopen it and the timer picks up where it is. You can also use the notification's Stop action.

---

## 9. The home-screen widget

The app includes a widget with three one-tap buttons: Water Eject, Dust Clean and Deep Clean.

**To add it:**

1. Long-press an empty area of the home screen.
2. Tap **Widgets**.
3. Find **SpeakMicClean** and drag the widget onto the home screen.

**To use it:** tap a button. The app opens and starts that cycle immediately. If a cycle is already running, the existing cycle continues; a second one is not started.

The widget is optional. If your launcher does not show widgets, you can ignore this feature; the app works exactly the same without it.

---

## 10. History, theme and language

Open the **gear icon** in the top-right corner of the home screen.

### History

The last **100 sessions** are stored on the phone. Each row shows the mode, the date and time, how long the session actually ran, and whether it completed or was stopped early.

Tap **Clear history** to delete all records. Clearing history does not affect any settings.

### Appearance

Choose **System default**, **Light** or **Dark**. "System default" follows the phone's dark-mode setting. Changes apply immediately.

### Language

Choose **System default**, **English** or **Français**. The whole app switches language immediately, including this session. The system default follows the phone's language. On Android 13 and newer, the app's language can also be changed from the phone's system settings under **Apps → SpeakMicClean → Language**.

---

## 11. Safety and precautions

**Read this before your first cycle.**

- **Do not use the app if the speaker is visibly damaged, torn or already distorted.** Sound can make existing damage worse.
- **Do not use it while headphones, earbuds or external speakers are connected.** The tone would play through them instead of the phone speaker, and loud tones in headphones can damage your hearing.
- **People with a pacemaker or an implanted medical device should consult a doctor before using strong vibration features.**
- **Start with shorter durations** and stop immediately if the speaker starts to sound worse, scratchy or distorted.
- **Keep the volume at a reasonable level.** The app raises media volume to maximum for effectiveness. If it feels too loud, lower the volume during the cycle or use a shorter custom cycle.
- **Do not run cycles more than once every few days.** The speaker is a mechanical part and needs rest.
- **Do not use the app as a repair tool.** If a phone has been in water for more than a moment, power it off and seek professional help. Water damage can affect far more than the speaker.
- **Do not put the phone in rice, on a heater or near a hairdryer.** These are common but harmful myths.
- Keep the phone on a stable surface so vibration cannot make it fall.

If you feel discomfort, dizziness or ringing in your ears, stop the cycle and move away from the sound.

---

## 12. Troubleshooting

| Problem | What to try |
|---------|-------------|
| The APK will not install | Allow "Install unknown apps" for your file manager; uninstall any older SpeakMicClean copy; confirm Android 8.0+; free up storage. |
| No sound | Turn media volume up; turn off Do Not Disturb (it can block the app's volume change); check that the phone is not connected to Bluetooth or headphones; try another mode. |
| Sound is very quiet | Some phones cap media volume in certain modes. Raise volume manually during the cycle. Remove the case if it covers the speaker. |
| No vibration | The phone may not have a vibration motor, or system vibration may be disabled in Settings → Sound and vibration. The sound still works. |
| No notification while running | Allow notifications for the app (Android 13+); check that the "Cleaning sessions" notification channel is not blocked. The cycle still runs without it. |
| App closes during a cycle | Some phone manufacturers aggressively stop background apps. Keep the app open, or disable battery optimisation for SpeakMicClean in system settings. |
| The timer seems stuck | Make sure you are on the latest APK from this folder. Older test versions had a broken timer; version 1.0.0 does not. |
| Widget is missing | Long-press the home screen → Widgets → SpeakMicClean. Some launchers hide third-party widgets. |
| Language did not change | Pick the language again in Settings. If the phone has a per-app language override in system settings, it may take priority. |
| History is empty after reinstalling | Uninstalling the app deletes its private storage, including history. This is normal. |
| Phone gets warm during a cycle | Normal for long Deep Clean cycles at high volume. Stop if it becomes hot. |

---

## 13. Frequently asked questions

**Does this really remove water from my phone?**
It can help move droplets out of the speaker grille, which is where most "muffled after a splash" problems live. It cannot dry the inside of the phone. If the phone fell into water, power it off and get it checked.

**Is it safe for my speaker?**
Short cycles at normal listening levels are safe for most modern phones. The tones are not louder than music at full volume. Stop if you hear distortion, and do not run cycles constantly.

**Can it damage my hearing?**
The tone is loud by design. Keep the phone at arm's length during a cycle and never hold it against your ear. Do not use it with headphones.

**Can I use it with Bluetooth speakers or headphones?**
No. The sound must come out of the phone's own speaker. Disconnect Bluetooth audio first.

**Does it clean the microphone?**
No. The app only plays sound. It does not record, so the microphone is not cleaned. The name is historical.

**How often should I use it?**
Once every few days at most, and only when you notice muffled sound or after a splash. More cycles do not clean better.

**Does it need the internet?**
No. The app has no internet permission at all.

**Will it work on tablets?**
Yes, on Android 8.0+ tablets, as long as they have a speaker and (optionally) a vibrator. The layout adapts to larger screens, though it is optimised for phones.

**Does it keep running if I lock the screen?**
Yes. The cycle runs in a foreground service with an ongoing notification. Battery savers from some manufacturers may still stop it; see the troubleshooting table.

**Why does the volume change by itself?**
The app temporarily sets media volume to maximum for the strongest cleaning effect and restores your previous level when the cycle ends. If the app is force-stopped mid-cycle, Android may leave the volume high; just adjust it manually.

**Why is there no "Microphone" mode?**
Playing a tone cannot clean a microphone; microphones receive sound rather than produce it. The app focuses on what it can actually do.

---

## 14. Privacy

- The app has **no internet permission**. It cannot send anything anywhere.
- There are no accounts, ads, analytics, trackers or third-party services.
- All data (settings, custom values, session history) stays in the app's private storage on your phone.
- Session history contains only the mode, start time, duration and whether the session completed. No audio is recorded.
- Uninstalling the app removes all of its data.

See `TECHNICAL.md` for the exact storage keys and formats.

---

## 15. Uninstalling and resetting

- **Uninstall:** long-press the app icon → App info → Uninstall. This deletes the app and all of its data, including history.
- **Reset settings without uninstalling:** open the phone's Settings → Apps → SpeakMicClean → Storage → Clear storage. This resets theme, language, custom values and history.
- **Clear history only:** use the button in the app's Settings screen.

---

## 16. For developers

Everything needed to rebuild the app is inside `Source/`. Full details are in `TECHNICAL.md`.

### Requirements

| Tool | Version |
|------|---------|
| Android Studio | Any recent version (Ladybug or newer recommended) |
| JDK | **17 or 21** for builds; Android Studio's bundled JDK 25 is too new for Gradle 8.7 |
| Android SDK Platform | 35 |
| Gradle | 8.7 (wrapper included) |
| Android Gradle Plugin | 8.6.1 |
| Kotlin | 2.0.21 |

### Build from the command line

Open a terminal in `Source/` and run:

```bat
gradlew.bat assembleDebug
```

Or run `build_apk.bat`, which sets up the SDK path automatically and prints the APK location.

The APK is written to:

```
Source\app\build\outputs\apk\debug\app-debug.apk
```

### Run the unit tests

```bat
gradlew.bat testDebugUnitTest
```

### Open in Android Studio

1. Open Android Studio.
2. Choose **Open** and select the `Source` folder (not the outer folder).
3. Set **Gradle JDK** to 17 or 21 in Settings → Build, Execution, Deployment → Build Tools → Gradle.
4. Wait for the sync to finish, then press Run.

### Release builds

`Source/app/build.gradle.kts` enables code shrinking for release builds, but no signing configuration is included. To publish, create your own keystore, add a `signingConfigs` block, and run `gradlew.bat assembleRelease`. Never commit a keystore or its passwords.

### Key facts

- Application ID: `com.example.speakmicclean`
- Version: `1.0.0` (versionCode `1`)
- Minimum SDK: 26 (Android 8.0)
- Target/compile SDK: 35
- Language: Kotlin, Jetpack Compose, Material 3
- No internet permission; all data is local

---

## 17. Known limitations

- The APK is a **debug build**, not a Play Store release. It installs normally but is not uploaded to any store.
- The release build configuration is present but **not signed**, and was not exercised as part of this package.
- If the app process is killed mid-cycle by the system or a task killer, the original volume may not be restored. Adjust volume manually if needed.
- Cleaning effectiveness depends heavily on the phone's speaker design, the amount of water or dust, and how the phone is positioned. Results are not guaranteed.
- History is stored as a simple local list; there is no backup, export or cloud sync.
- Only English and French are translated. Adding another language requires new string resources (see `TECHNICAL.md`).
- The widget starts presets only; it cannot start a custom cycle.
- No automated UI tests are included; the unit tests cover tone generation, profile limits and duration formatting.

---

## 18. Credits

Built with Kotlin and Jetpack Compose. Tone and vibration patterns are inspired by widely shared water-eject techniques; they are not medically or manufacturer endorsed.

© 2026 SpeakMicClean. All rights reserved.

**Happy cleaning — and keep the speaker facing down.**
