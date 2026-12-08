# SpeakMicClean — Technical Documentation

Companion to `README.md`. This document describes how the app is built, how every file fits together, the exact audio and vibration behaviour, data formats, and how to modify or rebuild the project. It is written to be readable by a developer who is new to the project, and by a technically curious user.

---

## Contents

1. [Overview](#1-overview)
2. [Technology stack](#2-technology-stack)
3. [Project structure](#3-project-structure)
4. [Architecture](#4-architecture)
5. [Runtime flow of a cleaning cycle](#5-runtime-flow-of-a-cleaning-cycle)
6. [Audio subsystem](#6-audio-subsystem)
7. [Vibration subsystem](#7-vibration-subsystem)
8. [Session controller and state](#8-session-controller-and-state)
9. [Foreground service and notifications](#9-foreground-service-and-notifications)
10. [Data persistence](#10-data-persistence)
11. [UI layer](#11-ui-layer)
12. [Resources, theme and localization](#12-resources-theme-and-localization)
13. [Manifest and permissions](#13-manifest-and-permissions)
14. [Build system](#14-build-system)
15. [Testing](#15-testing)
16. [Known limitations and future work](#16-known-limitations-and-future-work)
17. [Extension recipes](#17-extension-recipes)
18. [Glossary](#18-glossary)

---

## 1. Overview

SpeakMicClean is a single-module Android application written in Kotlin with Jetpack Compose. It generates PCM audio in real time, plays it through the phone's media stream, and runs a matching vibration pattern. A foreground service keeps the session alive while the app is in the background, and the progress is published through a cold `StateFlow` that both the UI and the notification observe.

There is no backend, no network access, no database server and no third-party SDK. All state is local.

Key design goals:

- One active cleaning session at a time, owned by a single controller.
- Accurate timing that does not drift and does not depend on UI composition.
- Audio generated on a background thread with fixed memory use (no large buffers, no audio files).
- Volume restored reliably, including on cancellation.
- All user-visible text localized; all colours defined for light and dark mode.
- A buildable, self-contained source folder with a Gradle wrapper.

---

## 2. Technology stack

| Component | Version | Notes |
|-----------|---------|-------|
| Kotlin | 2.0.21 | Kotlin 2.0 Compose compiler plugin |
| Android Gradle Plugin | 8.6.1 | Requires JDK 17+ |
| Gradle | 8.7 | Wrapper committed in `Source/` |
| Compose BOM | 2025.01.00 | Aligns all Compose artifacts |
| Material 3 | via BOM | UI components and colour system |
| compileSdk / targetSdk | 35 | Android 15 |
| minSdk | 26 | Android 8.0 |
| Java bytecode | 17 | `sourceCompatibility`, `targetCompatibility`, `jvmTarget` |
| DataStore Preferences | 1.1.1 | Settings and session history |
| Kotlin Coroutines | 1.9.0 | Controller, audio loop, UI scopes |
| AndroidX Lifecycle | 2.8.7 | ViewModels and lifecycle-aware collection |
| AndroidX Activity Compose | 1.9.3 | `setContent`, edge-to-edge |
| AndroidX AppCompat | 1.7.0 | Base activity and per-app locales |
| AndroidX Core KTX | 1.15.0 | Notifications and compat helpers |
| JUnit | 4.13.2 | Unit tests |

Dependencies are declared in `Source/gradle/libs.versions.toml` and referenced through type-safe aliases in `Source/app/build.gradle.kts`.

---

## 3. Project structure

```
Source/
├── build.gradle.kts                 Root build script (plugin aliases only)
├── settings.gradle.kts              Repositories, module inclusion
├── gradle.properties                JVM args, AndroidX, caching
├── gradle/
│   ├── libs.versions.toml           Version catalog
│   └── wrapper/                     Gradle 8.7 wrapper (jar + properties)
├── gradlew / gradlew.bat            Wrapper launchers
├── build_apk.bat                    Windows helper that builds the debug APK
├── .gitignore
└── app/
    ├── build.gradle.kts             App module configuration
    ├── proguard-rules.pro           Project R8 rules (currently empty)
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── java/com/example/speakmicclean/...
        │   └── res/...
        └── test/java/...            Local unit tests
```

### 3.1 Kotlin source files

| File | Responsibility |
|------|----------------|
| `MainActivity.kt` | Single activity. Applies edge-to-edge, requests `POST_NOTIFICATIONS` on Android 13+, handles widget launch intents, hosts Compose content. |
| `SpeakMicApplication.kt` | `Application` subclass. Lazily creates the shared `AppContainer`. |
| `AppContainer.kt` | Manual dependency injection: repositories, audio engine, vibration engine, controller. |
| `audio/AudioEngine.kt` | Builds and drives an `AudioTrack`; raises and restores media volume; plays one `CleaningProfile`. |
| `audio/ToneGenerator.kt` | Pure Kotlin PCM synthesizer. Mixes fixed tones and an optional linear sweep into interleaved stereo 16-bit frames. |
| `audio/VibrationEngine.kt` | Wraps `Vibrator` / `VibratorManager`; builds one-shot or pulsed waveforms from a profile. |
| `cleaning/CleaningMode.kt` | Enum of the four modes, each with title, description and icon resource IDs. |
| `cleaning/CustomCleaning.kt` | User-editable custom parameters with range constants and `normalized()`. |
| `cleaning/CleaningProfile.kt` | Immutable runtime recipe: tones, optional sweep, duration, pulse timing, intensity. `create()` maps mode + custom values to a profile. |
| `cleaning/CleaningState.kt` | Sealed state: `Idle` or `Running(profile, elapsedMs)` with computed `remainingMs` and `progress`. |
| `cleaning/CleaningController.kt` | Owns the active session, timing, audio/vibration lifecycles and history recording. |
| `cleaning/CleaningService.kt` | Foreground service (`mediaPlayback`) that starts/stops sessions and mirrors progress into a notification. |
| `cleaning/DurationFormat.kt` | `formatDuration(millis)` → `m:ss`, rounding partial seconds up. |
| `data/SettingsRepository.kt` | DataStore-backed theme and custom-values settings. |
| `data/SessionRepository.kt` | DataStore-backed session history, stored as a JSON array string. |
| `data/SessionRecord.kt` | History model plus JSON serialization helpers. |
| `data/ThemeMode.kt` | `SYSTEM`, `LIGHT`, `DARK` with safe parsing from storage. |
| `data/AppLanguage.kt` | `SYSTEM`, `ENGLISH`, `FRENCH` with BCP 47 tags and tag parsing. |
| `ui/SpeakMicApp.kt` | App root: collects theme, applies `SpeakMicCleanTheme`, switches Home/Settings with back handling. |
| `ui/home/HomeViewModel.kt` | Combines selected mode, custom settings and controller state into `HomeUiState`; delegates actions. |
| `ui/home/HomeScreen.kt` | Home UI: status card, countdown ring, mode grid, custom sliders, safety note. |
| `ui/settings/SettingsViewModel.kt` | Theme, language and history state; clear-history action. |
| `ui/settings/SettingsScreen.kt` | Settings UI: appearance, language, history, about and precautions. |
| `ui/theme/Color.kt` | Hand-tuned light and dark Material 3 colour schemes. |
| `ui/theme/SpeakMicCleanTheme.kt` | Theme selection and system bar icon appearance. |
| `widget/SpeakMicWidget.kt` | Home-screen widget with three preset buttons. |

### 3.2 Resource files

| Path | Purpose |
|------|---------|
| `res/values/strings.xml` | English UI strings, notification strings, precautions. |
| `res/values-fr/strings.xml` | French translations of every string. |
| `res/values/colors.xml` | Launcher background and widget colours. |
| `res/values/themes.xml` | `Theme.SpeakMicClean` inherits `Theme.AppCompat.DayNight.NoActionBar`. |
| `res/layout/speakmic_widget.xml` | Widget layout: title and three preset buttons. |
| `res/xml/speakmic_widget_info.xml` | Widget provider metadata (180×120 dp minimum, resizable). |
| `res/xml/locales_config.xml` | Declares `en` and `fr` for per-app language settings. |
| `res/drawable/ic_water_drop.xml` | Water Eject icon. |
| `res/drawable/ic_air.xml` | Dust Clean icon. |
| `res/drawable/ic_cleaning_services.xml` | Deep Clean icon. |
| `res/drawable/ic_tune.xml` | Custom mode icon. |
| `res/drawable/ic_play.xml` | Start button icon. |
| `res/drawable/ic_stop.xml` | Stop button icon. |
| `res/drawable/ic_launcher_foreground.xml` | Adaptive launcher foreground. |
| `res/mipmap-anydpi-v26/ic_launcher*.xml` | Adaptive launcher icons. |

All icons are vector drawables; the project contains no raster images and therefore no density-specific PNGs.

### 3.3 Test files

| File | Covers |
|------|--------|
| `test/.../audio/ToneGeneratorTest.kt` | Total frame count, headroom of a mixed multi-tone + sweep signal. |
| `test/.../cleaning/CleaningProfileTest.kt` | Preset durations, custom clamping, duration formatting. |

---

## 4. Architecture

```
┌─────────────────────────────────────────────────────────────────────┐
│ MainActivity (AppCompatActivity)                                    │
│  ├─ notification permission launcher                                │
│  ├─ widget intent: ACTION_START_MODE + EXTRA_MODE                   │
│  └─ setContent { SpeakMicCleanApp() }                               │
└───────────────┬─────────────────────────────────────────────────────┘
                │ Compose
                ▼
┌──────────────────────────────┐        ┌──────────────────────────────┐
│ HomeScreen / SettingsScreen  │        │ SpeakMicCleanTheme           │
│  ▲                           │        │  (light/dark colour scheme)  │
│  │ StateFlow (lifecycle)      │        └──────────────────────────────┘
│ HomeViewModel / SettingsVM   │
└───────────────┬──────────────┘
                │ start / stop
                ▼
┌──────────────────────────────┐   startForegroundService
│ CleaningService              │──────────────────────────────┐
│  ACTION_START / ACTION_STOP  │                              │
│  notification observer       │                              │
└───────────────┬──────────────┘                              │
                │ controller.start(profile)                    │
                ▼                                              ▼
┌─────────────────────────────────────────────────────────────────────┐
│ CleaningController (application-scoped)                             │
│  ├─ StateFlow<CleaningState>                                        │
│  ├─ session job: tick loop (250 ms)                                 │
│  ├─ AudioEngine.play(profile)          [Dispatchers.IO]             │
│  ├─ VibrationEngine.start/stop         [main]                       │
│  └─ SessionRepository.add(record)      [after each session]         │
└───────────────┬──────────────────────────────┬──────────────────────┘
                │                              │
                ▼                              ▼
┌──────────────────────────────┐   ┌──────────────────────────────┐
│ AudioTrack (streaming PCM)   │   │ Vibrator / VibratorManager   │
│  ToneGenerator → stereo 16bit│   │  one-shot or waveform        │
└──────────────────────────────┘   └──────────────────────────────┘

DataStore Preferences
  ├─ settings.preferences_pb   (theme, custom values)
  └─ sessions.preferences_pb   (JSON array, max 100)
```

The controller is application-scoped, so it survives activity recreation. The service exists to keep the process in the foreground and to expose progress outside the app; it does not generate audio itself.

---

## 5. Runtime flow of a cleaning cycle

### 5.1 Starting from the app

1. The user taps Start on `HomeScreen`.
2. `HomeViewModel.startCleaning()` reads `uiState.value` (selected mode + custom values) and calls `CleaningService.start(context, mode, custom)`.
3. `CleaningService.start` builds an `Intent` with `ACTION_START` and the mode name, frequency, duration and intensity as extras, then calls `ContextCompat.startForegroundService`.
4. `onStartCommand` receives `ACTION_START`:
   - Rebuilds a `CustomCleaning` from extras (defaults if missing).
   - Calls `CleaningProfile.create(mode, custom)`.
   - Calls `controller.start(profile)`. The controller synchronously sets state to `Running(profile, 0)` and returns `true` if no session is active.
   - Creates the notification channel if needed and calls `ServiceCompat.startForeground(..., FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)`.
   - Starts observing controller state for notification updates.
5. The controller launches the session coroutine on `Dispatchers.Main.immediate`:
   - Records `startedAt` (wall clock) and `clockStart` (`SystemClock.elapsedRealtime()`).
   - Starts vibration.
   - Runs a `coroutineScope` containing:
     - an audio job on `Dispatchers.IO`;
     - a tick loop on main that updates elapsed time every 250 ms.
6. `AudioEngine.play` raises media volume, builds the audio track, streams PCM until the profile duration is exhausted, waits 100 ms to drain, then releases the track and restores volume in `finally`.
7. When elapsed time reaches the profile duration, the tick loop exits; `coroutineScope` waits for the audio job (which also ends at that point). The session `finally` block:
   - stops vibration;
   - publishes `CleaningState.Idle`;
   - builds a `SessionRecord` with the actual elapsed time and `completed = elapsed >= duration`;
   - launches an independent coroutine to persist the record.
8. The service observer sees `Idle` after having seen `Running`, removes the foreground notification and calls `stopSelf()`.
9. UI collectors see `Idle` and return to the "Ready" panel.

### 5.2 Stopping early

1. UI Stop button calls `HomeViewModel.stopCleaning()` → `controller.stop()`; the notification Stop action calls `ACTION_STOP` on the service → same controller method.
2. `controller.stop()` cancels the session job.
3. Cancellation propagates to the tick loop and the audio job. `AudioTrack.write` is blocking, so cancellation is observed at the next chunk boundary (up to ~1,024 frames, about 23 ms of audio at 44.1 kHz, plus system buffering).
4. All `finally` blocks run: vibration stops, volume is restored, `AudioTrack` is released, state becomes `Idle`, and a record is stored with `completed = false`.
5. The service removes its notification and stops.

### 5.3 Starting from the widget

1. `SpeakMicWidget` sends `PendingIntent.getActivity` targeting `MainActivity` with `ACTION_START_MODE` and the mode name. Request code is `mode.ordinal`, so each button has a stable, distinct pending intent.
2. `MainActivity.onCreate` (fresh launch) or `onNewIntent` (activity already alive) calls `handleIntent`.
3. The activity maps the name to `CleaningMode`, then starts `CleaningService` with default custom values. Presets ignore custom values, so this is harmless.
4. The activity comes to the foreground, which makes the foreground-service start legal on Android 12+.

### 5.4 Process and lifecycle notes

- The controller is created once per process by `AppContainer`. Activity recreation (rotation, theme change, locale change) does not affect an active session.
- If the process is killed, the session ends immediately; `START_NOT_STICKY` prevents Android from restarting the service with a stale intent.
- `HomeViewModel` uses `SharingStarted.WhileSubscribed(5_000)`, so brief configuration changes keep the state warm without leaking collection.
- The notification is updated at most once per second even though the state ticks every 250 ms.

---

## 6. Audio subsystem

### 6.1 Output format and track

| Setting | Value |
|---------|-------|
| Sample rate | 44,100 Hz |
| Channels | Stereo (`CHANNEL_OUT_STEREO`) |
| Encoding | 16-bit PCM (`ENCODING_PCM_16BIT`) |
| Transfer mode | `MODE_STREAM` |
| Usage | `USAGE_MEDIA` |
| Content type | `CONTENT_TYPE_MUSIC` |
| Chunk size | 1,024 frames (2,048 samples, 4,096 bytes) |
| Buffer size | max(system minimum, 16,384 bytes) |
| Drain delay | 100 ms after the last write |

Left and right channels receive identical samples, so the tone is mono content played through a stereo track. This avoids single-channel routing surprises on devices that only expose one speaker.

`AudioTrack` is built with the `AudioTrack.Builder` API, which is available from API 23; the project minimum is 26, so no legacy branch is needed.

### 6.2 Synthesis

For a profile with `n` fixed tones and an optional sweep, each output sample is:

```
mix = Σ sin(phase_i)  +  sin(phase_sweep)      (sweep term omitted if absent)
sample = round( mix * (0.95 / components) * 32767 )
```

Where `components = n + (1 if sweep else 0)`, and each oscillator maintains its own accumulated phase:

```
tone phase increment   = 2π · f / sampleRate
sweep phase increment  = 2π · f(t) / sampleRate
f(t)                   = startHz + (endHz − startHz) · (frameIndex / totalFrames)
```

Phases wrap to `[0, 2π)` after every sample. The sweep frequency is computed per sample from the frame position inside the whole profile, so it advances linearly across the full duration rather than per chunk.

The equal-weight mix means a Deep Clean profile at the start (165 Hz + 440 Hz + a 200 Hz sweep) has three components, each at roughly 31.7% of full scale. The 0.95 headroom factor keeps the theoretical peak below full scale; in practice, components rarely align in phase, so the perceived level is comfortable.

`ToneGenerator` has no Android dependencies, which is why it can be unit tested on the JVM.

### 6.3 Volume handling

- Before playback, the engine reads the current `STREAM_MUSIC` volume and maximum, then sets the stream to maximum with flag `0` (no UI).
- On completion, cancellation or error, the original value is restored in `finally`.
- Both writes are wrapped in `runCatching` because Do Not Disturb or device policy can reject volume changes; a rejected change must never crash the session.
- The app changes the stream volume, not the device's absolute volume keys UI; the physical buttons still work during a cycle.

### 6.4 Failure behaviour

- A failed or invalid track build surfaces through `AudioTrack` exceptions, which `CleaningController.playAudio` catches and logs. The timer and vibration still run, and the session is still recorded.
- `AudioTrack.write` returning a negative error code ends the audio loop early; the controller continues counting down.
- The audio job is a child of the session scope, so stopping the session cancels it deterministically.
- The engine restores volume even if the coroutine is cancelled, because restoration lives in `finally`.

---

## 7. Vibration subsystem

`VibrationEngine` resolves the correct service once:

- API 31+ (`S`): `VibratorManager.defaultVibrator`.
- API 26–30: `getSystemService(Vibrator::class.java)`.

`hasVibrator()` is checked before every effect; devices without a motor silently skip vibration. Amplitude is computed as `round(intensity × 255)`, clamped to `1..255`; intensity `0` returns without vibrating.

| Mode | Pulse on | Pulse off | Total duration | Shape |
|------|----------|-----------|----------------|-------|
| Water Eject | — | — | 30,000 ms | One continuous one-shot at full intensity |
| Dust Clean | 100 ms | 100 ms | 20,000 ms | Repeated pulse train, 100 cycles |
| Deep Clean | 500 ms | 200 ms | 60,000 ms | 85 strong pulses |
| Custom | — | — | 10,000–120,000 ms | One continuous one-shot at selected amplitude |

Waveforms are built with:

```kotlin
VibrationEffect.createWaveform(timings, amplitudes, -1)
```

`timings[0]` is the initial delay (always `0`), followed by alternating on/off entries. Repeat index `-1` means "play once". The number of cycles is `floor(duration / (on + off))`, minimum 1, so the waveform never runs noticeably past the session.

"Continuous" profiles use `VibrationEffect.createOneShot(durationMs, amplitude)`. On API 26+ this is the only code path; the legacy `vibrate(long)` overload is not used.

---

## 8. Session controller and state

`CleaningController` is the single source of truth for an active session.

```kotlin
sealed interface CleaningState {
    data object Idle : CleaningState
    data class Running(val profile: CleaningProfile, val elapsedMs: Long) : CleaningState {
        val remainingMs: Long   // (duration − elapsed), minimum 0
        val progress: Float     // elapsed / duration, clamped to 0..1
    }
}
```

Concurrency model:

- Scope: `SupervisorJob() + Dispatchers.Main.immediate + CoroutineExceptionHandler`.
- `start(profile)` is synchronous and idempotent while a job is active; it returns `false` rather than starting a second session.
- The tick loop uses `SystemClock.elapsedRealtime()`, which is monotonic and unaffected by wall-clock changes, so the countdown stays accurate if the user or network changes the time.
- Tick interval: 250 ms. UI and notification derive their display from the state; neither owns a timer.
- Audio runs on `Dispatchers.IO` inside `coroutineScope`, so the session cannot finish before audio has drained.
- The `finally` block is the only place that stops vibration and publishes `Idle`, guaranteeing cleanup on completion, cancellation and exceptions.
- History insertion uses the controller's independent scope, so it still completes if the session coroutine is being cancelled.
- A `CoroutineExceptionHandler` logs unexpected failures instead of crashing the app.

`SessionRecord.startedAtMillis` uses wall-clock time for display; timing itself uses the monotonic clock.

---

## 9. Foreground service and notifications

### 9.1 Service contract

| Property | Value |
|----------|-------|
| Class | `cleaning.CleaningService` |
| Started with | `ContextCompat.startForegroundService` |
| Actions | `ACTION_START`, `ACTION_STOP` |
| Return value | `START_NOT_STICKY` |
| Foreground type | `mediaPlayback` (declared in manifest and passed to `startForeground`) |
| Export | `false` |
| Binder | None (`onBind` returns null) |

The service is the only component allowed to promote the process to foreground. It is started from `MainActivity` (user-visible), which satisfies Android 12+ background-start restrictions.

### 9.2 Notification

| Property | Value |
|----------|-------|
| Channel ID | `cleaning_progress` |
| Channel name | `Cleaning sessions` (localized) |
| Importance | `IMPORTANCE_LOW` — no sound, no heads-up |
| Notification ID | `1001` |
| Title | `Cleaning: <mode>` |
| Text | `<m:ss> remaining` |
| Small icon | The selected mode's vector icon |
| Actions | Stop (`PendingIntent.getService`, unique request code 1) |
| Content intent | Opens `MainActivity` with `FLAG_ACTIVITY_SINGLE_TOP` (request code 0) |
| Flags | Ongoing, silent, only-alert-once, category service, priority low |
| Badge | Disabled on the channel |

Pending intents use `FLAG_IMMUTABLE`, as required from Android 12.

Notification updates are throttled by comparing whole remaining seconds; the observer skips redundant `notify` calls.

### 9.3 Permission handling

- `POST_NOTIFICATIONS` is requested by `MainActivity` on Android 13+ at first launch.
- If denied, the foreground service still runs (Android requires the service to post a notification, but the user has chosen not to see it in the drawer). The in-app timer is unaffected.
- The notification channel and foreground-service types are declared so Android 14+ accepts the start.

### 9.4 Shutdown paths

| Trigger | Result |
|---------|--------|
| Timer completes | Controller publishes `Idle`; service removes notification, `stopSelf()` |
| In-app Stop | `controller.stop()`; same cleanup |
| Notification Stop | `ACTION_STOP` → `controller.stop()`; observer cleans up |
| Task removed | Service is not stopped automatically (foreground); cycle continues |
| Process killed | Audio and vibration stop with the process; volume may remain raised (see limitations) |

---

## 10. Data persistence

Two Preferences DataStore instances are declared as file-level `Context` extensions:

| DataStore file | Property | Contents |
|----------------|----------|----------|
| `settings.preferences_pb` | `Context.settingsStore` | Theme, custom frequency/duration/intensity |
| `sessions.preferences_pb` | `Context.sessionStore` | JSON array of session records |

Both live under the app's private `files/datastore/` directory and are removed on uninstall.

### 10.1 Settings keys

| Key | Type | Default | Validation |
|-----|------|---------|------------|
| `theme_mode` | `String` | `SYSTEM` | Unknown names fall back to `SYSTEM` |
| `custom_frequency_hz` | `Float` | `165` | Clamped to 100–2000 |
| `custom_duration_seconds` | `Int` | `30` | Clamped to 10–120 |
| `custom_intensity_percent` | `Int` | `80` | Clamped to 10–100 |

Reads are normalized, so a corrupted or out-of-range value can never reach the audio engine. Writes normalize again before storing.

Language is intentionally **not** stored in DataStore. It is managed by `AppCompatDelegate.setApplicationLocales`, which persists the choice in AppCompat's own storage and integrates with Android 13's per-app language settings. An empty locale tag means "follow the system".

### 10.2 Session history format

The `sessions` preference is a single string containing a JSON array, newest first:

```json
[
  {
    "mode": "WATER_EJECT",
    "startedAt": 1765201234567,
    "elapsedMs": 30000,
    "completed": true
  },
  {
    "mode": "CUSTOM",
    "startedAt": 1765100000000,
    "elapsedMs": 12500,
    "completed": false
  }
]
```

| Field | Meaning |
|-------|---------|
| `mode` | `CleaningMode` enum name |
| `startedAt` | Unix epoch milliseconds, used for display only |
| `elapsedMs` | Actual time the session ran |
| `completed` | True only when the full profile duration was reached |

Rules:

- Maximum 100 records. New records are prepended; the oldest are trimmed.
- Malformed JSON returns an empty list instead of crashing.
- Individual malformed entries are skipped; valid neighbours are kept.
- Clearing history removes the key.
- Mode names are stored as strings. Renaming an enum constant would make old records unreadable; the decoder drops them safely. Add new modes rather than renaming existing ones.

---

## 11. UI layer

### 11.1 Root and navigation

`SpeakMicCleanApp` obtains a `SettingsViewModel` at the activity level, collects the theme, and wraps everything in `SpeakMicCleanTheme`. Navigation is deliberately minimal: a `rememberSaveable` `Screen` enum (`HOME`, `SETTINGS`) and a `BackHandler` that returns to Home from Settings. No Navigation Compose dependency is needed.

### 11.2 Home

`HomeViewModel` combines three flows:

1. `SavedStateHandle.getStateFlow("selected_mode", WATER_EJECT)` — survives activity recreation.
2. `SettingsRepository.customCleaning` — persisted custom values.
3. `CleaningController.state` — active session progress.

The result is a `HomeUiState`, exposed with `stateIn(WhileSubscribed(5 s), HomeUiState())`. `selectedProfile` is computed on demand via `CleaningProfile.create`.

`HomeScreen` contains:

- A `Scaffold` with a `TopAppBar` (app name, settings gear).
- A status card: "Ready" state with mode name, description and `Start · m:ss`; running state with a 200 dp circular progress ring, remaining time, mode title and a red Stop button.
- A two-column mode grid built from `CleaningMode.entries.chunked(2)`. Cards are disabled while a cycle runs; the selected card gets a primary border, container tint and icon tint.
- An animated custom panel with three sliders. Each slider keeps a local draft while dragging and commits on `onValueChangeFinished`, so DataStore is not written on every pixel of movement.
- A safety reminder in the body.

Icons are vector drawables loaded through `painterResource`, not Material icon fonts, keeping the APK small.

### 11.3 Settings

`SettingsViewModel` exposes:

- `themeMode` (eagerly shared, so the root always has a value);
- `history` (`WhileSubscribed`);
- `language`, initialized from `AppCompatDelegate.getApplicationLocales()` and updated through `setApplicationLocales`.

`SettingsScreen` is a scrollable list of `OutlinedCard` sections:

- **Appearance** — radio rows for System/Light/Dark.
- **Language** — System/English/Français. Applying a language recreates the activity automatically; the controller and active session survive because they are application-scoped.
- **History** — date/time per record via `DateFormat` in the current locale, duration, completion status, and a Clear button.
- **About** — version from `BuildConfig.VERSION_NAME`, a precautions list, copyright.

### 11.4 Theming

`SpeakMicCleanTheme` chooses between `LightColors` and `DarkColors`, resolving `SYSTEM` through `isSystemInDarkTheme()`. It also updates status/navigation bar icon appearance with `WindowCompat.getInsetsController`, walking the `ContextWrapper` chain to find the activity. Colours are a custom teal/blue palette; Material 3 derives the rest of the roles from the explicit scheme.

### 11.5 Widget

`SpeakMicWidget` extends `AppWidgetProvider`. On update it inflates `speakmic_widget.xml` through `RemoteViews`, attaches one `PendingIntent.getActivity` per preset button, and pushes the views for each widget ID. It uses the app's own `MainActivity` action rather than starting the service directly, which keeps background-start rules simple. The receiver is `exported="false"` because only the system needs to broadcast widget updates.

---

## 12. Resources, theme and localization

- Every user-visible string is defined in `res/values/strings.xml`; the French file mirrors all keys. Format strings use positional arguments (`%1$s`, `%1$d`).
- Mode titles/descriptions are `@StringRes` references on the enum, so Compose resolves them at composition time and they update instantly when the locale changes.
- `locales_config.xml` lists `en` and `fr`, enabling Android 13's per-app language screen.
- The widget layout also uses string resources, so it follows the app/system language.
- The app theme is a plain AppCompat DayNight theme; all actual styling is done by Compose. Only the window background and system bars rely on the XML theme.
- Launcher icons are adaptive (API 26+), matching `minSdk 26`; no legacy PNG mipmaps are required.
- All dimensions use `dp`/`sp`, so the UI scales with display size and font scale. Sliders and radio rows have content descriptions or text labels; icon-only buttons (settings, back) have `contentDescription`.

Adding a language requires:

1. `res/values-<tag>/strings.xml` with every key.
2. An entry in `res/xml/locales_config.xml`.
3. A new constant in `data/AppLanguage` and a label string.
4. A label mapping in `SettingsScreen.languageLabel`.

---

## 13. Manifest and permissions

| Permission | Type | Why |
|------------|------|-----|
| `VIBRATE` | Normal | Vibration patterns |
| `MODIFY_AUDIO_SETTINGS` | Normal | Raising/restoring media stream volume |
| `FOREGROUND_SERVICE` | Normal | Keeping a cycle alive in the background |
| `FOREGROUND_SERVICE_MEDIA_PLAYBACK` | Normal | Required for the `mediaPlayback` foreground type on Android 14+ |
| `POST_NOTIFICATIONS` | Runtime (Android 13+) | Showing the progress notification; requested at first launch |

There is **no** `INTERNET` permission, no location, no storage, no microphone and no camera access.

Manifest components:

- `application`: name `SpeakMicApplication`, label `@string/app_name`, adaptive icon, `localeConfig`, `enableOnBackInvokedCallback`, AppCompat theme.
- `MainActivity`: launcher intent filter, `exported="true"`, `singleTop` launch mode.
- `SpeakMicWidget` receiver: `APPWIDGET_UPDATE` filter, `exported="false"`, widget metadata pointing at `speakmic_widget_info.xml`.
- `CleaningService`: `exported="false"`, `foregroundServiceType="mediaPlayback"`.

---

## 14. Build system

### 14.1 Configuration

- `settings.gradle.kts` declares `google()`, `mavenCentral()` and `gradlePluginPortal()` for plugins, and locks dependency repositories to the same set with `FAIL_ON_PROJECT_REPOS`.
- The root `build.gradle.kts` only applies plugin aliases with `apply false`.
- The version catalog is the single source of dependency and plugin versions.
- `app/build.gradle.kts` sets namespace and application ID to `com.example.speakmicclean`, compile/target 35, min 26, version 1.0.0 (code 1), Java 17 bytecode and Kotlin JVM 17 via `compilerOptions`.
- `buildFeatures { compose = true; buildConfig = true }`; the Compose compiler plugin is applied through the Kotlin 2.0 plugin, so no `composeOptions` block is used.
- Release builds enable `isMinifyEnabled` and `isShrinkResources` with the default optimizer config plus `proguard-rules.pro`. No `signingConfigs` are defined, so release output is unsigned.
- `gradle.properties`: 2 GB heap, parallel builds, build cache, AndroidX, non-transitive R classes, official Kotlin style.

### 14.2 Toolchain requirements

The committed wrapper is Gradle **8.7**. It runs on JDK 17 through 22. The Android Studio JBR on this machine is **JDK 25**, which Gradle 8.7 does not support; builds must use a JDK 17 or 21.

A working local setup used for verification:

```
JAVA_HOME = C:\Program Files\Java\jdk-21.0.12
ANDROID_HOME = C:\Users\<user>\AppData\Local\Android\Sdk
```

with SDK Platform **35** and Build Tools **35.0.0** installed. Android Studio can be pointed at JDK 21 under Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK.

`local.properties` is machine-specific and intentionally absent from this package. Android Studio creates it on first sync. For command-line builds, either set `ANDROID_HOME`, or run `build_apk.bat`, which writes `local.properties` when it is missing.

### 14.3 Commands

From `Source/`:

```bat
gradlew.bat assembleDebug            :: APK at app/build/outputs/apk/debug/app-debug.apk
gradlew.bat testDebugUnitTest        :: JVM tests, report under app/build/reports/tests
gradlew.bat assembleRelease          :: unsigned, minified release APK
gradlew.bat clean                    :: remove build outputs
```

`build_apk.bat`:

1. Changes to its own directory.
2. If `local.properties` is missing, writes `sdk.dir=...` from `ANDROID_HOME` or `%LOCALAPPDATA%\Android\Sdk`.
3. Runs `gradlew.bat assembleDebug --console=plain`.
4. Prints the APK path or exits with code 1.

The first build needs network access to download dependencies; later builds work offline because artifacts are cached in `~/.gradle`.

### 14.4 APK

The supplied `SpeakMicClean-v1.0.0.apk` is the **debug** build produced by `assembleDebug`. Debug APKs are signed with the standard per-machine debug key, installable on any device, and not intended for store distribution. Its size is roughly 10.5 MB. It was rebuilt and verified from the final `Source/` layout.

### 14.5 Release checklist (if you publish)

1. Create a keystore and add a `signingConfigs` block reading credentials from environment variables or a local, ignored properties file.
2. Assign it to the `release` build type.
3. Verify R8 output on a physical device.
4. Increment `versionCode`/`versionName`.
5. Build an App Bundle (`bundleRelease`) for Play, or a signed APK for direct distribution.
6. Never commit the keystore or passwords.

---

## 15. Testing

### 15.1 Unit tests

Run:

```bat
gradlew.bat testDebugUnitTest
```

Coverage:

- **ToneGeneratorTest**
  - `generatesOneFramePerSampleForTheWholeDuration`: at an 8 kHz sample rate, a 1-second profile must yield exactly 8,000 stereo frames across all chunks.
  - `mixedOutputStaysWithinHeadroom`: a two-tone plus sweep mix must never exceed the 0.95 × 32767 headroom.
- **CleaningProfileTest**
  - Preset durations are 30 s, 20 s and 60 s.
  - Custom values (5 Hz, 999 s, 0% intensity) clamp to 100 Hz, 120 s, 0.1 intensity.
  - `formatDuration` handles 0 ms, 1 ms, 30 s and 65 s.

Both test classes are plain JVM tests; no device or emulator is required. Results were verified: 5 tests, 0 failures.

### 15.2 Manual test matrix

| Area | Test |
|------|------|
| Install | Fresh install on Android 13+; permission prompt appears; denial still allows use |
| Modes | Run all four; confirm tone character, vibration and duration |
| Timer | Countdown updates smoothly; notification time matches the ring |
| Stop | In-app Stop and notification Stop both end audio, vibration and notification |
| Background | Lock screen / switch apps; cycle continues; reopen to see progress |
| Rotation | Rotate during a cycle; session and timer continue |
| Locale | Switch to French; UI, widget and notification strings change; recreate is clean |
| Theme | System/light/dark across Home, Settings and dialogs |
| Custom | Move sliders, leave the screen, return; values persist and clamped values display |
| History | Completed and stopped sessions appear; clear removes all |
| Widget | Add widget; each button opens the app and starts the correct preset |
| Volume | Original media volume is restored after completion and after Stop |
| Edge | Vibration disabled device; Do Not Disturb; battery saver |

No instrumentation or Compose UI tests are included in this version.

---

## 16. Known limitations and future work

1. **Debug-only deliverable.** The APK is debug-signed; release signing is not configured.
2. **Release build unverified.** R8 rules are intentionally minimal; validate a minified build on hardware before shipping.
3. **Volume restore on process death.** If the process is force-killed mid-cycle, `finally` cannot run and media volume may stay at maximum. The foreground service makes this unlikely but not impossible.
4. **No microphone functionality.** By design; the name is historical.
5. **Custom mode is a single tone.** It does not expose sweep ranges or pulsing.
6. **History is local and unexported.** No backup, export or cross-device sync.
7. **No UI automation.** Only pure units are tested; Compose behaviour is verified manually.
8. **Widget presets only.** The widget cannot start Custom mode or stop an active cycle.
9. **No baseline profile.** Startup performance is acceptable but could be improved with a baseline profile.
10. **Two languages.** English and French; strings are structured so more can be added.
11. **Effectiveness varies by hardware.** Speaker enclosures and grille designs differ; no calibration is possible.

Possible next steps: release signing setup, baseline profile, more locales, sweep support in Custom, widget stop action, session export, and Compose UI tests.

---

## 17. Extension recipes

### Add a cleaning mode

1. Add a constant to `cleaning/CleaningMode.kt` with title, description and icon resources.
2. Add a branch to `CleaningProfile.create` defining tones/sweep/duration/pulse/intensity.
3. Add strings in both `values/strings.xml` and `values-fr/strings.xml`.
4. Add a vector drawable for the icon.
5. If pulsing vibration is desired, it is already driven by `pulseOnMs`/`pulseOffMs`; no engine change is needed.

The home grid, widget and history all iterate or reference the enum, so the new mode appears automatically in the grid. The widget has a fixed three-button layout; add a button if you want it there too, and handle its ID in `SpeakMicWidget.onUpdate`.

### Change preset values

Edit `CleaningProfile.create` in `cleaning/CleaningProfile.kt`. Durations are in milliseconds, intensities are `Float` in `0..1`, and pulse timings are in milliseconds. Keep presets within safe ranges.

### Change custom limits

Edit the constants in `cleaning/CustomCleaning.kt`. Sliders read their ranges from these constants, and `normalized()` enforces them. If you widen the frequency range, confirm the tone generator still sounds acceptable and update the README table.

### Change history retention

Edit `MAX_SESSIONS` in `data/SessionRepository.kt`. The list is rewritten on each insert, so very large values increase write cost; 100 is a deliberate balance.

### Add a language

1. Create `res/values-<tag>/strings.xml` with every key.
2. Add the locale to `res/xml/locales_config.xml`.
3. Add an enum entry and tag in `data/AppLanguage.kt`.
4. Add its label string and a branch in `SettingsScreen.languageLabel`.
5. Use a valid BCP 47 tag (for example `de`, `pt-BR`, `es`).

### Change the palette

Edit the explicit roles in `ui/theme/Color.kt`. Keeping both schemes in sync avoids unreadable contrast in one mode. Then check system bar icon contrast, which follows the resolved dark/light value.

### Add a widget action

1. Add a button to `res/layout/speakmic_widget.xml` with a unique ID.
2. Attach a `PendingIntent` in `SpeakMicWidget.onUpdate`, using a distinct request code.
3. Map the launched mode in `MainActivity.handleIntent` (the existing action/extra mechanism already supports any `CleaningMode`).
4. If you need a stop action, start `CleaningService` with a new exported-safe approach; the service's stop action is currently internal and triggered by the notification.

---

## 18. Glossary

| Term | Meaning |
|------|---------|
| **Hz (hertz)** | Cycles per second. A 165 Hz tone makes the speaker cone move back and forth 165 times each second. |
| **Sweep** | A tone that slides continuously from one frequency to another over time. |
| **PCM** | Pulse-code modulation: raw digital audio samples. The app generates 16-bit samples. |
| **Sample rate** | How many audio samples are produced per second. Here, 44,100. |
| **Headroom** | Deliberate reduction below the maximum sample value so a mix of tones never clips. |
| **AudioTrack** | Android's low-level API for playing raw PCM audio. |
| **Foreground service** | An Android service that shows an ongoing notification and is allowed to keep running while the app is not visible. |
| **DataStore** | AndroidX storage library used here for settings and history. |
| **StateFlow** | A Kotlin coroutine stream that always has a current value; used to publish session progress. |
| **Compose** | Android's declarative UI toolkit; the entire UI is written in it. |
| **Material 3** | Google's design system; supplies the components and colour roles. |
| **R8** | The code shrinker/optimizer used for release builds. |
| **APK** | The installable Android application package. |
| **Debug build** | A development build signed with a standard local key; installable, not store-ready. |
| **ADB** | Android Debug Bridge, a command-line tool for communicating with a device. |
| **PendingIntent** | A token that lets another app or the system perform an intent as your app later, used by notifications and widgets. |
| **Notification channel** | A user-visible category that controls sound, importance and blocking for notifications. |
| **Idempotent** | An operation that has the same effect whether called once or several times; `controller.start` refuses to start a second session. |
| **Monotonic clock** | A clock that only moves forward and is unaffected by time-zone or wall-clock changes; used for timing. |
