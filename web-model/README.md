# SwitchControl — browser working model

An interactive, static browser model of the SwitchControl single-switch
accessibility app. It mirrors the Android app (Kotlin + Jetpack Compose + MVVM)
screen for screen and uses the same scan order, labels and state rules, so the
interface can be demonstrated and tested on a machine without an Android device
or emulator.

It is **not** the production app. It makes **no** network, telephony, SMS,
media-key or Home Assistant requests, and every simulated result is labelled.

## Run it

The model is plain HTML/CSS/JavaScript with no build step, dependencies or
network access. Serve the `web-model/` folder so that `../styles.css` etc. stay
relative to `index.html`:

```powershell
# from the project root
py -m http.server 8080 --bind 127.0.0.1 --directory web-model
```

Then open **http://127.0.0.1:8080/**.

Opening `web-model/index.html` directly also works in modern browsers.

The signed Android release APK is delivered alongside the model at
`web-model/SwitchControl.apk` (and at `http://127.0.0.1:8080/SwitchControl.apk`
while the local server is running).

## Files

| File | Purpose |
|---|---|
| `index.html` | Static shell with the side rail, screen container and modal root |
| `styles.css` | Material 3-inspired theme, responsive rail, large targets and scanner highlight |
| `js/core.js` | Settings and `localStorage`, simulated runtime, scanner engines, routing, modal system, switch key handling, shared helpers |
| `js/screens-system.js` | Onboarding, dashboard, settings hub, scan controls, scan speeds, switch input, accessibility setup, appearance, help, about |
| `js/screens-profile.js` | Launch sign-in, PIN keypad and PIN setup, profile screen and PIN/reset dialogs |
| `js/screens-apps.js` | Phone calls, messages, media, smart home, emergency and their dialogs |
| `app.js` | Legacy single-file prototype, no longer loaded by `index.html` |

Scripts load in this order: `core.js`, `screens-system.js`,
`screens-profile.js`, `screens-apps.js`.

## Using it with one switch

- **Space or Enter** activates the highlighted option (configurable in Settings).
- **Left / Right / Up / Down arrows** move the highlight manually.
- **Tab** reaches text fields and sliders; while a text field is focused the
  switch key types normally instead of scanning.
- **Escape** dismisses a dialog, matching Android Back.
- The scan bar at the bottom shows the current highlight, position, speed and a
  progress bar, with Pause/Resume, Restart and Read aloud controls.
- Pressing the switch while scanning is paused resumes scanning instead of
  selecting, matching the app.
- Every card, dial key and dialog option is a real button, so mouse and
  keyboard also work.

## Screens and behaviour

| Area | What the browser model covers |
|---|---|
| Launch sign-in | Optional local PIN lock, guest when no PIN, numeric keypad, reset app lock, sign out |
| PIN setup | 4–8 digit PIN, confirm step, salted SHA-256 hash, returns to Login/Profile |
| Onboarding | Explanations, switch key and scan speed choices, Skip / Start |
| Dashboard | Welcome hero, start/pause scanning, faster/slower scan, feature cards, status chips |
| Phone calls | Contacts permission gate, search, favourites (matched by last 10 digits), call confirmation, simulated call card with cancel, dial pad with confirm |
| Messages | Recipient picker and manual number entry, phrase bank categories with favourites and search, custom phrases, scannable A–Z keyboard with word prediction / sentence starters / spelling fixes / Speak, demo conversations, send confirmation |
| Media | Volume and mute controls, demo playlist with labelled simulated playback, progress ticker, play/pause/next/previous, track picker |
| Smart home | Simulated grouped devices (lights, fans, climate, plugs), overview counts, power/brightness/fan speed/temperature controls, automation presets, connection settings form, clearly marked demo mode |
| Emergency | Contact editor, three predefined messages, practice mode, confirmation dialogs with Cancel first, simulated practice call/message |
| Settings | Theme, text size, button size, high contrast, reduced motion, switch key and detect flow, scan speed, direction and strategy, sound and speech |
| Profile | Display name, stored-preference summary, PIN management, reset profile with confirmation |

Preferences are stored in `localStorage` under `switchcontrol.settings.v1`.
The optional PIN is stored only as a salted hash (or a non-crypto fallback
where `crypto.subtle` is unavailable). It is a convenience UI lock, not
encryption of the stored data.

### What is simulated (honestly)

- **Calls**: example contacts are shown after "Allow contacts access" (nothing
  is read from the device). Calls and practice calls are local simulations; the
  UI says no call is being placed.
- **Messages**: non-demo sends have no transport in a static page and report
  that the message was not sent; nothing is mutated. Demo messaging stores
  conversations only in page memory, resets when leaving the Messages screen,
  and is labelled "Demo mode".
- **Media**: the demo player advances a local timeline and produces no audio.
  Non-demo media keys report that no active media session exists and do nothing.
- **Smart home**: demo mode uses persistent in-memory simulated devices only.
  Saving real Home Assistant settings clears the list and reports an honest
  connection error because the browser model never makes network requests.
- **Emergency**: practice mode is simulated only. Non-practice call/SMS actions
  ask for confirmation and then report that the browser model cannot perform
  them; they never contact anyone or emergency services.
- **Text-to-speech**: uses the browser's `speechSynthesis` when available;
  otherwise the Speak controls stay silent.

## Responsive layout

- Phones (< 600 px): single-column layout.
- Tablets / desktop (≥ 600 px): persistent side navigation rail for top-level
  screens; sub-screens show a Back control.

## Verification

- All four JavaScript modules pass `node --check`.
- A headless Chrome CDP smoke test exercised 214 checks with 0 failures across
  boot/login, keyboard switch input, onboarding, calls (permission, search,
  favourites, confirm, simulated call, dial pad), messages (phrase bank,
  favourites, search, keyboard suggestions and shift, demo and non-demo send,
  picker, conversation history), media (demo ticker, controls, track picker),
  smart home (overview, grouped devices, all dialogs, preset effects, save
  connection honest error), emergency (editor, message cycle, confirmations,
  practice and non-practice paths), PIN create/unlock/reset, and profile reset.
- The Android side is the real deliverable; its JVM tests run with
  `.\gradlew.bat test`. No physical Android device or emulator was available in
  this environment, so APK installation and hardware switches/calls/SMS have
  not been exercised on-device.
