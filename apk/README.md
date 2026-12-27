# SwitchControl

**One Switch. More Independence.**

Android accessibility application that lets a person operate a phone with a **single physical switch**. The app scans the available options, highlights them one at a time, and activates the highlighted option when the switch is pressed.

This README belongs to the signed APK package in the `apk/` folder.

| Detail | Value |
|---|---|
| App name | SwitchControl |
| Version | 2.0.0 (versionCode 2) |
| Package name | `com.switchcontrol.app` |
| Supported Android | Android 10 (API 29) and above |
| Target / compile SDK | API 35 |
| APK file | `apk/SwitchControl.apk` |
| APK size | 2,858,467 bytes |
| SHA-256 | `F155AB385CC929B4609B1680D4A639824C64999202F5F9B857F17415F1AF77AE` |
| Developer | Naghul Aadhithya M (25BCS069) |
| Additional contributor | SANJAY N |

---

## App Name

**SwitchControl**

Tagline: **One Switch. More Independence.**

SwitchControl is designed for people with severe motor limitations who can use one adaptive switch but cannot reliably use touch gestures, multi-finger controls or small on-screen buttons.

---

## Description

SwitchControl adds a complete single-switch scanning layer to an Android phone.

- Every feature screen exposes large scannable cards and buttons.
- The current option is shown with a strong highlight using both border and fill.
- In **automatic mode**, the highlight moves on a timer and a switch press selects it.
- In **manual mode**, a short press moves to the next option and a long press (700 ms or more) selects.
- **Sequential**, **row-column** and **group** scanning strategies are implemented.
- With the Android accessibility service enabled, SwitchControl can also scan buttons and fields in **other apps**, draw a visible overlay, perform click/long-click/focus/scroll actions, and offer global Back, Home, Recent apps and Notifications actions.
- Calls, messages, media controls, smart-home controls and emergency contact actions are included.
- All preferences are stored locally with Android DataStore. There is no account, analytics or advertising.

The app is an assistive tool, not a medical device. It does not directly contact public emergency services; for a public emergency, use the phone's emergency dialer.

---

## 5 Features

### 1. Single-switch input and multi-strategy scanning

- Works with USB/Bluetooth switches, keyboards, gamepads and other devices that Android sees as a keyboard/HID device.
- Configurable switch key with a **Detect key** flow; Space is the default, with quick choices for Enter, D-pad center, Gamepad A, Button 1, F1 and Volume down.
- Debounce setting from 150 to 1500 ms (default 500 ms) to prevent accidental double presses.
- 700 ms long-press selection in manual mode and a 700 ms activation cooldown against duplicate presses.
- Sequential, row-column and group scanning; forward or backward direction; scan interval from 0.5 to 10 seconds.
- Optional sound, vibration and spoken-label feedback through Android TextToSpeech.
- Pause/resume, restart, current-label display, scan position and progress bar on every feature screen.

### 2. Cross-app accessibility scanning

- Uses a real Android `AccessibilityService`, enabled by the user from Android Settings with system consent.
- Reads the active window's accessibility tree and collects visible, enabled, interactive elements (up to 120 targets, depth 40, label length 64).
- Draws a non-touchable accessibility overlay highlight with the user's chosen colour and thickness.
- Performs click, long-click, focus and scroll actions, and always offers **Back**, **Home**, **Recent apps** and **Notifications** as global actions.
- Persistent foreground notification with **Pause / Resume / Select / Stop** controls.
- If an element cannot be activated, the app reports the real failure instead of pretending it worked.
- Android does not allow control of the lock screen, secure password fields, some system dialogs or apps that block accessibility.

### 3. Calls, contacts and messages with offline text assistance

- **Calls:** reads contacts only after `READ_CONTACTS` permission is granted; supports search, favourites, a dial pad and confirmation before calling. With `CALL_PHONE` it starts the call; otherwise it opens the dialer.
- **Messages:** phrase bank with 16 preset phrases, favourites, custom phrases, search, recipient picker and a scannable A-Z keyboard.
- **Text assistance:** four suggestions at a time, six sentence starters, offline word prediction and spelling correction, plus a **Speak** key for spoken preview.
- **SMS:** sends through `SmsManager` when `SEND_SMS` is granted, supports multipart SMS, waits up to 30 seconds for the real network sent-receipt, and otherwise opens the user's messaging app with the message ready.
- Inbox reading is deliberately not enabled because `READ_SMS` is not declared in this app.

### 4. Daily-living controls: media, smart home and emergency

- **Media:** standard play/pause, next and previous media keys, plus volume up/down, mute/unmute and volume indicators. Media keys reach whichever app owns the active media session.
- **Smart home:** Home Assistant REST integration supporting lights, switches, fans, climate and input_boolean entities. Controls include power, brightness, fan speed, temperature and three automation presets: **Evening**, **Away** and **Comfort**.
- **Smart-home demo mode:** five simulated devices (two lights, one fan, one air conditioner, one smart plug) let the interface be tested without a real server. Demo devices are always labelled **Simulated**.
- **Emergency:** stores one emergency contact and three predefined messages, shows a preview, and asks for confirmation with **Cancel** first before any call or message.
- **Practice mode:** simulates emergency calls and messages without contacting anyone.

### 5. Personalisation, onboarding and local profile lock

- Scannable first-run onboarding with three explanation pages, switch-key choice, scan-speed presets and a finish page.
- Dashboard with eight feature actions, faster/slower scan controls, status chips and last switch input.
- Appearance settings: System/Light/Dark theme, text scale 85-160%, button scale 85-140%, high contrast and reduced motion.
- Local profile: display name and a summary of stored preferences; Reset profile and Reset all settings.
- Optional local sign-in PIN: 4-8 digits, stored only as a salted SHA-256 hash; guest mode is available when no PIN is set.
- Responsive layout: phones use the dashboard hub; tablets/desktop windows at least 600 dp wide show a side navigation rail.
- Help and About screens explain hardware support, permissions, privacy and limitations.

### Simulated / demo functionality (clearly labelled)

- Calls are simulated only when the device has no telephony feature and no dialer app, or in the browser model.
- Demo messaging, the demo media player, smart-home demo devices and emergency practice mode are explicitly labelled and never claim a real action occurred.
- Breath and head-tap switches are supported only through external HID hardware or a future vendor SDK integration; the phone cannot sense them directly.
- The signed APK is the real Android app; the `web-model/` folder is a separate static demonstration model.

---

## Sequence of Coding

The project was built in stages, with each stage committed to the local `main` branch (35 commits in total):

| Stage | Commit(s) | Work completed |
|---|---|---|
| 1. Setup and foundations | `2216f6a`, `ad3d8b1`, `28e6b83`, `c7c48c6`, `ad45127`, `5499b35` | Initial repository, Android project architecture, Material 3 design system, dashboard, responsive navigation and personalised accessibility settings |
| 2. Scanning engine | `7bd7e9d`, `73d74d0`, `f143db1`, `59cf7e9`, `3c0d485` | Automatic scanning engine, single-switch selection and activation, multi-input architecture, multiple scanning modes, feedback and safety |
| 3. Feature modules | `fea0081`, `db6aa90`, `fb54630`, `7e9aeac`, `b836205`, `dfb7abb`, `d5adb2f`, `b2f5927`, `3e02a59`, `2be302b`, `2c1dda0` | Calls and contacts, messaging, predictive text, media controls, text-to-speech, smart-home dashboard and controls, profiles/preferences, emergency assistance, onboarding and calibration |
| 4. Quality and release | `f38550a`, `7214f63`, `89c7e96`, `fcf3682`, `bbd3130` | Accessibility compliance, JVM tests and fixes, performance work, privacy/error handling and release finalisation |
| 5. Browser model and hardening | `6e789a9`, `0ce5667` | Interactive browser working model; release hardening and removal of optional permissions |
| 6. Local sign-in and parity | `14a2058`, `786ab6d`, `6989b42`, `070d9b1`, `d0b20b8`, `1d9412e` | Local profile sign-in and shortcuts, browser-model mirroring, sign-in at launch with guest option, screenshots, back controls and screen-for-screen browser model rebuild |
| 7. APK delivery | Release build | `assembleDebug` / `test` / `assembleRelease`; JVM tests passed; signed release APK generated and copied to `apk/SwitchControl.apk` |

### Coding-to-APK flow

1. Set up Android SDK 35, Build-Tools 35.0.0, JDK 17+ and the Gradle 8.11.1 wrapper.
2. Build the UI, domain, repository and platform layers.
3. Add scanning, accessibility, feature modules and tests.
4. Run `.\gradlew.bat test` and confirm `BUILD SUCCESSFUL`.
5. Build the minified, resource-shrunk release APK with local keystore signing (`keystore.properties` and `keystore/` are not committed to Git).
6. Verify the APK signature and SHA-256 hash, then deliver the file from `apk/SwitchControl.apk`.

---

## Technical Aspects

| Area | Implementation |
|---|---|
| Language | Kotlin 2.0.21 |
| UI | Jetpack Compose (BOM 2024.12.01), Material 3, Material Icons Extended |
| Architecture | MVVM with `AndroidViewModel`; repository/service layer; manual `ServiceLocator`; single Activity; 19 navigation routes |
| State and async | Kotlin Coroutines 1.9.0, StateFlow and SharedFlow |
| Persistence | DataStore Preferences, file `switch_control_settings`, app-private storage |
| Accessibility | `AccessibilityService`, `AccessibilityNodeInfo`, `TYPE_ACCESSIBILITY_OVERLAY`, `performGlobalAction` |
| Foreground service | `ScanForegroundService`, type `specialUse`, notification channel `scan_controls`, notification ID 42 |
| Input | Android key events from HID/keyboard/gamepad; configurable key filter; debouncer; press interpreter; single-owner input router |
| Telephony/messaging | `ACTION_CALL`, `ACTION_DIAL`, `SmsManager`, `ContactsContract` |
| Media/feedback | `AudioManager` media keys and volume/mute, `ToneGenerator`, `Vibrator`, `TextToSpeech` |
| Smart home | Built-in `HttpURLConnection` + `org.json`; Home Assistant GET `/api/states` and POST `/api/services/{domain}/{service}`; 10 s connect / 15 s read timeouts |
| Security | Salted SHA-256 local PIN with 16-byte salt and constant-time comparison; app data excluded from Android backup/transfer rules; optional permissions with honest fallbacks |
| Dependencies | AndroidX, Kotlin and JUnit only; no third-party networking, analytics or advertising SDK |
| Release build | Gradle 8.11.1, Android Gradle Plugin 8.7.3, JDK 17 target, R8 minification and resource shrinking |
| Testing | 24 JVM test files containing 106 `@Test` cases; static browser model passes 214 headless Chrome checks with 0 failures |

### Input and scanning workflow in code

- External switch -> Android key event -> debounce/key match -> `SwitchPressInterpreter`.
- `SwitchInputRouter` delivers the command to only one active scanner: the in-app scanner on the current screen, or the accessibility `ScanController` when another app is being used.
- In-app scanning uses pure `SequentialScanEngine`, `RowColumnScanEngine` and `GroupScanEngine` classes.
- Cross-app scanning re-reads the accessibility tree after screen changes (250 ms) and after selections (400 ms).
- During text entry, the switch key is released so Space/Enter can type normally.

---

## Outcomes

- Complete Android accessibility app built with five implemented feature areas.
- **35 Git commits**, fully traceable development history from setup to release.
- **24 test files / 106 JVM tests**, completed with `BUILD SUCCESSFUL`.
- **Signed release APK** generated and verified with APK Signature Scheme v2:
  - File: `apk/SwitchControl.apk`
  - Size: **2,858,467 bytes**
  - SHA-256: `F155AB385CC929B4609B1680D4A639824C64999202F5F9B857F17415F1AF77AE`
  - Signer DN: `CN=SwitchControl, OU=Demo, O=SwitchControl, C=IN`
  - Certificate SHA-256: `eda1e4538b78846106734c36cbe6fb8b34a94d2c43e172a8d0e2257dcd08295b`
- Separate static browser working model built for demonstration without Android hardware; 214 headless browser checks passed with 0 failures.
- Real permissions are optional and have honest fallbacks; simulated/demo features are explicitly labelled.
- Local-first privacy: no account, no analytics, no advertising; settings stay in app-private storage and are excluded from Android backup/transfer rules.
- Known verification limit: no physical Android device or emulator was available during final documentation verification, so real switch pairing, on-device installation, live calls/SMS and live Home Assistant control must be tested on the target phone.

---

## How It Reaches the End User

SwitchControl is delivered as a **signed APK file**, not through the Google Play Store.

### Delivery path

1. Developer builds the signed release APK.
2. Final APK is placed at **`apk/SwitchControl.apk`**.
3. The APK is shared directly with the end user by USB cable, Bluetooth file transfer, email attachment, cloud drive link or local file transfer.
4. The end user opens the APK on an Android 10+ phone.
5. Android may show its standard confirmation prompt for installing an app from a directly shared APK; the user allows installation only if they trust the source.
6. The app is installed and appears in the phone's app list as **SwitchControl**.

### First-time setup for the end user

1. **Connect the switch** - pair a Bluetooth switch or connect a USB/OTG switch in Android Settings. Most commercial switches work like a keyboard.
2. **Open SwitchControl** - wait for the splash screen, then sign in with **Continue without a PIN** (guest) or create a 4-8 digit PIN.
3. **Complete onboarding** - choose the switch key (Space or Enter), choose scan speed, and finish onboarding.
4. **Verify the switch key** - go to **Settings -> Switch input -> Detect key** and press the switch; adjust debounce if one press registers twice.
5. **Enable accessibility (for other apps)** - **Settings -> Accessibility service** and enable SwitchControl in Android's accessibility settings with system consent.
6. **Optional permissions** - allow contacts, calls, SMS or notifications only when the matching feature is needed; every permission has a fallback.
7. **Optional setup** - add an emergency contact, and for smart-home control enter a Home Assistant URL and long-lived token (or keep demo mode).
8. **Start using** - return to the dashboard and press the switch when the option you want is highlighted.

### Daily use

- In SwitchControl: highlight moves -> press switch -> action opens -> confirm with Cancel first.
- In other apps: enable the accessibility service -> start scanning from the Scan controls screen or notification -> use Back, Home, Recent apps and Notifications as global targets.
- The persistent notification can pause, resume, select or stop cross-app scanning.

### Supported hardware

| Device | Support |
|---|---|
| Bluetooth/USB accessibility switch | Yes, when it presents itself as a keyboard/HID device |
| Keyboard, gamepad or adaptive controller | Yes, as key events |
| Breath switch or head-tap switch with HID output | Yes, through the HID device |
| Phone's own sensors as a breath/head-tap switch | No; requires external hardware or a future vendor SDK |
| Devices with no telephony or dialer | Calls run in clearly labelled simulated mode |

---

## Workflow

### End-user workflow

```
Open SwitchControl
        |
        v
Splash -> Sign in (guest / local PIN)
        |
        v
First launch? -- Yes --> Onboarding (switch key + scan speed)
        | No
        v
Dashboard
        |
        +--> Calls / Messages / Media / Smart home / Emergency / Settings
        |
        v
Current screen starts scanning
        |
        v
Scanner highlights the next option
        |
        v
User presses the single switch
        |
        +--> Automatic mode: select highlighted option
        +--> Manual mode: short press = next, long press = select
        |
        v
Optional confirmation dialog (Cancel first)
        |
        v
Action is performed
   /            |              \
In-app action  Android call/SMS  Accessibility action
   \            |              /
        |
        v
Result or real error message shown -> scanner refreshes
```

### System workflow

```
Switch hardware / HID device
        |
        v
Android key event
        |
        v
Key match + Debouncer + Press Interpreter
        |
        v
SwitchInputRouter (single active owner)
        |
        +--> In-app SwitchScanner
        |       - Sequential / Row-column / Group
        |       - Highlight + feedback + speech
        |       - Confirm -> action
        |
        +--> Accessibility ScanController (other apps)
                - NodeScanner reads accessibility tree
                - HighlightOverlay draws highlight
                - Performs action or reports failure
                - Foreground notification controls
        |
        v
DataStore for preferences / real Android services for calls, SMS, media and Home Assistant
```

### Delivery workflow

```
Source code in repository
        |
        v
Gradle test (106 JVM tests) -> BUILD SUCCESSFUL
        |
        v
Gradle release build + local keystore signing
        |
        v
Signed APK verified (v2 signature + SHA-256)
        |
        v
Copied to apk/SwitchControl.apk
        |
        v
Shared with end user -> Installed on Android 10+ phone -> Onboarding -> Daily use
```

---

## Feature Enhancement

Possible future enhancements, kept separate from the features already implemented:

- **On-device validation:** test installation, switch pairing, calls, SMS and overlay behaviour across multiple Android phones and tablets.
- **Vendor switch SDKs:** add proprietary breath and head-tap adapters through the existing `AssistiveInputSource` interface.
- **More smart-home platforms:** add adapters behind `SmartHomePlatformAdapter` while keeping Home Assistant as the implemented backend.
- **SMS inbox support:** system SMS thread reading only if distribution policy and the default-SMS-app role allow it; currently `READ_SMS` is intentionally omitted.
- **Accessibility refinements:** broader user testing with switch-access and TalkBack users, plus more layout checks on foldables and large screens.
- **Richer media control:** show active media metadata/artwork and more playback options where Android exposes them.
- **Localisation:** add additional UI languages and translated phrase banks after user requirements are confirmed.

---

## APK Checklist

- [x] Signed release APK present at `apk/SwitchControl.apk`
- [x] APK Signature Scheme v2 verified
- [x] APK SHA-256 recorded above
- [x] Version 2.0.0 (`versionCode` 2)
- [x] Minimum Android 10 (API 29)
- [x] 106 JVM tests passed
- [x] Simulated and demo features clearly labelled
- [x] No existing application source or APK modified while creating this README
