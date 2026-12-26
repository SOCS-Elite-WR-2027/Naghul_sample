# SwitchControl

**One Switch. More Independence.**

> Documentation repository for **SwitchControl** (`com.switchcontrol.app` v2.0.0), copied and structured from the `25BCS069` SwitchControl project (branch `main`, commit `1d9412e`, 35 commits).

## Contents

1. [Name of the App](#1-name-of-the-app)
2. [Parameters](#2-parameters)
3. [Sequence of Coding](#3-sequence-of-coding)
4. [Technical Aspects](#4-technical-aspects)
5. [Deliverables & Verification](#5-deliverables--verification)
6. [Honest Disclosures & Limitations](#6-honest-disclosures--limitations)

---

## 1. Name of the App

| Attribute | Details |
|---|---|
| **App Name** | **SwitchControl** |
| **Tagline** | One Switch. More Independence. |
| **Package / Application ID** | `com.switchcontrol.app` |
| **Version** | `2.0.0` (`versionCode` `2`) |
| **Category** | Android accessibility / assistive technology application |
| **Platform** | Android 10 (API 29) and above; `compileSdk` / `targetSdk` `35` |
| **Student / Developer** | **Naghul Aadhithya M** — `25BCS069` (34 of 35 commits) |
| **Additional Contributor** | **SANJAY N** (1 of 35 commits) |
| **Companion Model** | Static browser working model (`web-model/`) — see [web-model/README.md](web-model/README.md) |

### Overview

SwitchControl is an Android accessibility app for people with severe motor limitations who operate a phone with a **single physical switch**. It scans the interactive options on screen, highlights them one at a time, and activates the highlighted option when the switch is pressed.

The app provides two complementary scanning paths:
- **In-app scanning** (`SwitchScanner`) across every feature screen (automatic or manual mode, sequential / row-column / group strategies).
- **Cross-app scanning** (`SwitchAccessibilityService` + `NodeScanner` + `ScanController` + `HighlightOverlay`) to operate other compatible apps, plus global Back, Home, Recent apps, and Notifications actions.

Core feature areas include Phone Calls, Messages (with offline phrase bank and word prediction), Media Control, Smart Home (Home Assistant REST API with clearly labelled demo mode), Emergency Contact (confirm-first with practice mode), Onboarding, Accessibility/Appearance Settings, and an optional local Profile PIN lock.

---

## 2. Parameters

All user preferences are stored locally in Android DataStore Preferences (`switch_control_settings`) and clamped/defaulted by `toAppSettings()` when read.

### 2.1 Build & Platform Parameters

| Parameter | Value |
|---|---|
| `applicationId` / `namespace` | `com.switchcontrol.app` |
| `versionCode` / `versionName` | `2` / `2.0.0` |
| `minSdk` | `29` (Android 10) |
| `compileSdk` / `targetSdk` | `35` / `35` |
| Java / Kotlin JVM target | `17` |
| Gradle Wrapper | `8.11.1` |
| Android Gradle Plugin (AGP) | `8.7.3` |
| Kotlin / Compose Plugins | `2.0.21` |
| Compose BOM | `2024.12.01` |
| Release Build | `isMinifyEnabled = true`, `isShrinkResources = true`, ProGuard/R8 |
| Release Signing | Local untracked `keystore.properties` (unsigned when absent) |
| Required SDK | Android SDK Platform 35, Build-Tools 35.0.0, JDK 17+ |

### 2.2 Scanning & Input Parameters

| Parameter | Default | Range / Options | Notes |
|---|---|---|---|
| `scanIntervalMs` | `2000 ms` | `500–10000 ms` (step `250 ms`) | Presets: `1000`, `2000`, `3000`, `5000 ms` |
| `scanMode` | `AUTO` | `AUTO`, `MANUAL` | Manual: short press = Next, ≥700 ms = Select |
| `scanStrategy` | `SEQUENTIAL` | `SEQUENTIAL`, `ROW_COLUMN`, `GROUP` | Pure Kotlin scan sequences |
| `scanDirection` | `FORWARD` | `FORWARD`, `BACKWARD` | Controls timer advance direction |
| `rowColumnColumns` | `2` | `1–4` | Used by row-column strategy |
| `groupSize` | `4` | `2–8` | Used by group strategy |
| `appScanningEnabled` | `true` | Boolean | Enables in-app scanning |
| `switchKeyCode` | `62` (`KEYCODE_SPACE`) | Any key via **Detect key** | Quick options: Space, Enter, D-pad center, Gamepad A, Button 1, F1, Volume down |
| `switchSource` | `KEYBOARD` | Keyboard, Bluetooth, USB, Breath (HID), Head-tap (HID), On-screen | Breath/head-tap require external HID or vendor SDK |
| `debounceMs` | `500 ms` | `150–1500 ms` | Rejects switch bounce / rapid repeats |
| Long-press threshold | `700 ms` | Fixed | Manual mode only (`ScanDefaults.LONG_PRESS_MS`) |
| Activation cooldown | `700 ms` | Fixed | Prevents duplicate activation (`ActivationGuard`) |
| Cross-app `MAX_TARGETS` | `120` | Fixed | `NodeScanner` target cap |
| Cross-app `MAX_DEPTH` | `40` | Fixed | Accessibility tree traversal limit |
| Cross-app `MAX_LABEL` | `64 chars` | Fixed | Truncated label length |
| Cross-app refresh delays | `250 ms` / `400 ms` | Fixed | After screen change / after selection |

### 2.3 Feedback, Appearance & Accessibility Parameters

| Parameter | Default | Range / Options |
|---|---|---|
| `highlightColorArgb` | `0xFF2563EB` | ARGB color (brand blue `#2563EB`, teal `#14B8A6`) |
| `highlightThicknessDp` | `3 dp` | `1–8 dp` |
| `soundFeedback` | `true` | Boolean (`ToneGenerator` on accessibility stream) |
| `vibrationFeedback` | `true` | Boolean (`Vibrator` / `VibratorManager`) |
| `audioGuidance` | `false` | Boolean (Android `TextToSpeech`) |
| `speechRate` | `1.0` | `0.5–2.0` |
| `speechVolume` | `1.0` | `0.0–1.0` |
| `themeMode` | `SYSTEM` | `SYSTEM`, `LIGHT`, `DARK` |
| `fontScale` | `1.0` | `0.85–1.6` |
| `buttonScale` | `1.0` | `0.85–1.4` |
| `highContrast` | `false` | Boolean |
| `reducedMotion` | `false` | Boolean |
| Responsive breakpoints | `600 dp`, `840 dp` | `<600 dp` compact hub; `600–839 dp` side rail; `≥840 dp` expanded side rail |

### 2.4 Profile, Security, Communication & Smart-Home Parameters

| Parameter | Default / Limit | Notes |
|---|---|---|
| `displayName` | empty | Max `60` characters |
| `pinHash`, `pinSalt` | empty | Optional `4–8` digit PIN; 16-byte random salt + SHA-256 (convenience lock, not encryption) |
| `onboardingCompleted` | `false` | Preserved on **Reset all settings** |
| `favoriteNumbers` | empty set | Matched by last 10 digits |
| `customPhrases` | empty set | Max `50` phrases, `200` chars each |
| Default phrase bank | `16` phrases | Greetings (4), Help (4), Emergency (3), Daily needs (5) |
| Word suggestions | Up to `4` | Offline `WordAssist` (63-word vocabulary, 6 sentence starters, Levenshtein edit distance 1–2) |
| SMS receipt timeout | `30 s` | Waits for real sent-receipt broadcast |
| Contacts limit | Favorites + `40` | Plus manual dial pad |
| Smart-home domains | `light`, `switch`, `fan`, `input_boolean`, `climate` | Brightness `5–100%`, fan `1–100%`, temp `16–30 °C` |
| Home Assistant timeouts | `10 s` connect, `15 s` read | REST API with `Authorization: Bearer <token>` |
| `smartHomeDemoMode` | `true` | 5 simulated devices when true or credentials blank |
| Demo conversations / tracks | `3` / `3` | Clearly labelled simulated / no audio output |
| Emergency preset messages | `3` | Always confirm-first with **Cancel** first |
| Browser model storage key | `switchcontrol.settings.v1` | `localStorage`; zero external requests |

### 2.5 Reset Semantics

| Action | Effect |
|---|---|
| Login → Reset app lock | Clears `pinHash` & `pinSalt`; unlocks session |
| Profile → Remove app lock | Clears `pinHash` & `pinSalt`; keeps all other settings |
| Profile → Lock now | Clears in-memory `ProfileSession.unlocked` and returns to Sign in |
| Profile → Reset profile | Clears `displayName` & `customPhrases`; keeps `favoritePhrases` & other settings |
| Settings → Reset all settings | Clears preferences and restores defaults, preserving only `onboardingCompleted` |

---

## 3. Sequence of Coding

### 3.1 High-Level Development Stages

1. Repository setup & SwitchControl architecture
2. Material 3 design system, themes, dashboard & responsive navigation
3. Accessibility settings, automatic scanning engine, selection/activation & multi-input router
4. Multiple scanning modes, feedback & selection safety
5. Feature modules: calls/contacts, messaging, offline predictive text, media, TTS, smart home, profiles, emergency, onboarding & compliance
6. Unit tests, performance optimisation, privacy/error handling & release hardening
7. Static browser working model (`web-model/`) rebuilt to match Android screen for screen
8. Local profile sign-in, guest option, screenshots & documentation

### 3.2 Chronological Commit History (35 commits on `main`)

| # | Commit | Date | Milestone / Change |
|---:|---|---|---|
| 1 | `2216f6a` | 2026-12-16 | Initial commit (`25BCS069`) |
| 2 | `ad3d8b1` | 2026-12-22 | Initialise SwitchControl project architecture |
| 3 | `28e6b83` | 2026-12-22 | Establish SwitchControl design system and themes |
| 4 | `c7c48c6` | 2026-12-22 | Build main accessibility dashboard |
| 5 | `ad45127` | 2026-12-22 | Implement responsive accessible navigation |
| 6 | `5499b35` | 2026-12-23 | Add personalised accessibility settings |
| 7 | `7bd7e9d` | 2026-12-23 | Implement automatic single-switch scanning engine |
| 8 | `73d74d0` | 2026-12-23 | Implement single-switch selection and activation |
| 9 | `f143db1` | 2026-12-23 | Add multi-input switch management architecture |
| 10 | `59cf7e9` | 2026-12-23 | Introduce multiple accessible scanning modes |
| 11 | `3c0d485` | 2026-12-23 | Enhance scanning feedback and selection safety |
| 12 | `fea0081` | 2026-12-23 | Build accessible calls and contacts interface |
| 13 | `db6aa90` | 2026-12-23 | Implement single-switch accessible messaging |
| 14 | `fb54630` | 2026-12-23 | Add predictive text and communication assistance |
| 15 | `7e9aeac` | 2026-12-23 | Resolve README merge conflict |
| 16 | `b836205` | 2026-12-23 | Implement single-switch media controls |
| 17 | `dfb7abb` | 2026-12-23 | Integrate text-to-speech accessibility assistance |
| 18 | `d5adb2f` | 2026-12-23 | Build accessible smart home dashboard |
| 19 | `b2f5927` | 2026-12-23 | Implement smart device controls and automation |
| 20 | `3e02a59` | 2026-12-23 | Add user profiles and persistent preferences |
| 21 | `2be302b` | 2026-12-23 | Introduce accessible emergency assistance |
| 22 | `2c1dda0` | 2026-12-23 | Add accessible onboarding and switch calibration |
| 23 | `f38550a` | 2026-12-23 | Improve application-wide accessibility compliance |
| 24 | `7214f63` | 2026-12-23 | Add application tests and resolve functional issues |
| 25 | `89c7e96` | 2026-12-23 | Optimise responsiveness and application performance |
| 26 | `fcf3682` | 2026-12-23 | Strengthen application privacy and error handling |
| 27 | `bbd3130` | 2026-12-23 | Finalise SwitchControl accessibility application (release) |
| 28 | `6e789a9` | 2026-12-23 | Add interactive browser working model |
| 29 | `0ce5667` | 2026-12-23 | Harden release build and trim optional permissions |
| 30 | `14a2058` | 2026-12-24 | Add local profile sign-in and accessibility shortcuts |
| 31 | `786ab6d` | 2026-12-24 | Mirror login and accessibility shortcuts in the web model |
| 32 | `6989b42` | 2026-12-24 | Show sign-in at launch with a guest option |
| 33 | `070d9b1` | 2026-12-24 | Add sign-in screenshots from the working model |
| 34 | `d0b20b8` | 2026-12-24 | Add a return control to sub-screens in the web model |
| 35 | `1d9412e` | 2026-12-25 | Rebuild browser model to match Android screen for screen |

### 3.3 Build & Release Workflow

```powershell
# 1. Debug APK
.\gradlew.bat assembleDebug

# 2. JVM Unit Tests (24 files, 106 tests)
.\gradlew.bat test --offline --no-daemon "-Pkotlin.incremental=false" --console=plain

# 3. Signed Release APK (requires local untracked keystore.properties)
.\gradlew.bat assembleRelease --no-daemon "-Pkotlin.incremental=false" --console=plain

# 4. Verify APK signature (Android SDK Build-Tools 35.0.0)
& "$env:ANDROID_HOME\build-tools\35.0.0\apksigner.bat" verify --verbose --print-certs web-model\SwitchControl.apk
```

---

## 4. Technical Aspects

### 4.1 Technology Stack

| Layer | Technology / Version |
|---|---|
| Language | Kotlin `2.0.21` |
| UI Toolkit | Jetpack Compose (BOM `2024.12.01`), Material 3, Material Icons Extended |
| Architecture | MVVM (`AndroidViewModel`), repository/service interfaces, Coroutines `1.9.0`, `StateFlow`/`SharedFlow` |
| Navigation | Navigation Compose `2.8.5` (19 routes, 6 top-level destinations) |
| Lifecycle | Lifecycle Runtime / Compose / ViewModel `2.8.7`, Activity Compose `1.9.3`, Core KTX `1.15.0` |
| Persistence | Android DataStore Preferences `1.1.1` |
| Accessibility | `AccessibilityService`, `AccessibilityNodeInfo`, `TYPE_ACCESSIBILITY_OVERLAY`, `performGlobalAction`, foreground service (`specialUse`) |
| Telephony & Messaging | `Intent.ACTION_CALL` / `ACTION_DIAL`, `SmsManager`, `ContactsContract` |
| Media & Feedback | `AudioManager` (`dispatchMediaKeyEvent`, `STREAM_MUSIC`), `ToneGenerator`, `Vibrator`/`VibratorManager`, `TextToSpeech` |
| Smart Home | Built-in `HttpURLConnection` + `org.json` REST client for Home Assistant |
| Testing | JUnit `4.13.2`, `kotlinx-coroutines-test` `1.9.0`, AndroidX Test / Espresso / Compose UI Test |
| Build & Optimisation | Gradle `8.11.1`, AGP `8.7.3`, JDK `17`, R8/ProGuard minification & resource shrinking |
| Browser Model | Static HTML5, CSS, vanilla JS (4 modules), Web Speech API (no external libraries) |
| Third-Party SDKs | None |

### 4.2 Architecture & Package Structure

Single-activity Compose application (`MainActivity` → `SwitchControlRoot` → `AppNavHost`) with manual dependency location via `ServiceLocator`.

```text
app/src/main/java/com/switchcontrol/app/
├── accessibility/   AccessibilityService, NodeScanner, ScanController, HighlightOverlay
├── calls/           ContactsRepository, CallLauncher, System & Simulated CallService
├── data/            DataStore-backed SettingsRepositoryImpl
├── domain/          AppSettings, ScanModels, enums, repository contracts
├── input/           SwitchInputHandler, Debouncer, SwitchPressInterpreter, SwitchInputRouter, AssistiveInputSource
├── media/           MediaController, DemoMediaPlayer
├── messages/        MessagesRepository, DemoMessagingService, PhraseBank, WordAssist, ComposerText
├── navigation/      Route (19 routes), TopLevelDestination (6), NavigationLayout, AppNavHost
├── scanner/         Sequential / RowColumn / Group engines, ActivationGuard, rememberSwitchScanner
├── security/        LocalPin (salted SHA-256), in-memory ProfileSession
├── service/         ScanSession, ScanForegroundService, NotificationHelper (channel scan_controls, ID 42)
├── settings/        SettingsKeys, pure DataStore mapping (toAppSettings / writeAppSettings)
├── smarthome/       SmartHomeRepository, SimulatedDeviceTransport, HomeAssistantDeviceAdapter, HomeAssistantClient
├── ui/              Material 3 theme/tokens, reusable components, ViewModels, screens, adaptive side rail
└── utils/           ServiceLocator, feedback, speech, formatters, permission helpers
```

### 4.3 One Switch, One Owner (Input & Scanning Pipeline)

- Foreground key presses enter through `SwitchInputHandler` (`onPreviewKeyEvent`); cross-app filtered key events enter through `SwitchAccessibilityService.onKeyEvent()`.
- `Debouncer` filters bounce/repeat events; `SwitchPressInterpreter` handles `AUTO` (press = Select) vs `MANUAL` (short press = Next, ≥700 ms = Select).
- `SwitchInputRouter` publishes commands as a `SharedFlow`. When an in-app scanner is active (`inAppScanActive == true`), the cross-app `ScanController` stands aside so a single switch press is **never handled twice**.
- `SwitchInputGate` suspends switch capture during text entry so Space/Enter can type normally.
- `ActivationGuard` enforces a 700 ms cooldown after activations.
- Consequential actions use `SwitchActionDialog` with **Cancel first**.

### 4.4 Permissions, Privacy & Honest Fallbacks

| Permission | Purpose | If Denied / Unavailable |
|---|---|---|
| `INTERNET` | Home Assistant REST calls only | Demo mode / honest connection error |
| `CALL_PHONE` | Direct one-press calling | Opens system dialer (`ACTION_DIAL`) |
| `READ_CONTACTS` | Display contacts as scannable cards | Manual number entry / dial pad |
| `SEND_SMS` | Send SMS with real sent receipt | Opens messaging app (`ACTION_SENDTO`) |
| `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_SPECIAL_USE` | Keep cross-app scanning active | Service cannot run in foreground |
| `POST_NOTIFICATIONS` | Show Pause/Resume/Select/Stop notification | Service runs; notification may be hidden |
| `VIBRATE` | Haptic feedback | No vibration |
| `BIND_ACCESSIBILITY_SERVICE` | Cross-app scanning & highlight overlay | Only in-app scanning works |

- `READ_SMS` is **deliberately not declared** in the release build.
- No account, cloud backend, analytics, advertising, microphone, camera, location, or call-log access.
- `backup_rules.xml` and `data_extraction_rules.xml` exclude `sharedpref` and `datastore` from backup/transfer.
- Screen content read by `AccessibilityService` stays in memory only — never stored or transmitted.
- `LocalPin` uses a 16-byte `SecureRandom` salt, SHA-256 hash, and constant-time comparison (`MessageDigest.isEqual`).
- `keystore/` and `keystore.properties` are excluded from Git.

---

## 5. Deliverables & Verification

| Deliverable | Evidence / Result |
|---|---|
| Android source code | 91 Kotlin main files under `app/src/main/java/com/switchcontrol/app` |
| JVM unit tests | 24 test files, 106 `@Test` cases — `BUILD SUCCESSFUL` |
| Signed release APK | `2,858,467` bytes; SHA-256 `F155AB385CC929B4609B1680D4A639824C64999202F5F9B857F17415F1AF77AE`; APK Signature Scheme v2 verified (RSA 2048) |
| Debug APK | `60,253,506` bytes (`app/build/outputs/apk/debug/app-debug.apk`) |
| Browser working model | `web-model/` — 4 JS modules pass `node --check`; headless Chrome CDP smoke test: **214 checks passed, 0 failed** |
| Git history | 35 commits on `main` (34 by Naghul Aadhithya M, 1 by SANJAY N) |

---

## 6. Honest Disclosures & Limitations

- **On-device testing:** No physical Android device or emulator was available in the documentation environment; live Bluetooth/USB switch pairing, telephony/SMS, and Home Assistant control require target-device testing.
- **Not a medical device:** SwitchControl cannot contact public emergency services on its own.
- **Simulated/demo modules:** Simulated calls, demo messaging, demo media (no audio), demo smart-home devices (5 in-memory), emergency practice mode, and debug-only breath/head-tap adapters are explicitly labelled as simulated.
- **Hardware limits:** Breath and head-tap switches require external HID hardware or a vendor SDK implementing `AssistiveInputSource`.
- **Android platform limits:** Cross-app scanning cannot operate the lock screen, secure password fields, some system dialogs, or apps that block accessibility. Row-column and group strategies apply to in-app screens; cross-app scanning follows the accessibility tree order.
- **Local PIN scope:** Convenience UI lock only — does not encrypt DataStore.
- **Home Assistant security:** Cleartext HTTP is allowed for local servers; HTTPS and a restricted, revocable long-lived token are recommended outside a trusted home network.
