# Privacy and data handling

SwitchControl is a local-first accessibility app. There is no account, no
analytics, no advertising and no tracking SDK.

## What is stored on the device

All preferences live in the app's private DataStore
(`switch_control_settings`), readable only by SwitchControl:

- Accessibility preferences: theme, text and button scale, contrast, reduced
  motion, speech rate and volume.
- Switch and scanning configuration: selected key, input source, debounce,
  scan interval, strategy and direction.
- Communication helpers: your display name and phrases you saved.
- Emergency contact name and number, and favourite phone numbers.
- The optional Home Assistant address and long-lived token, only if you enter
  them.

No message content is stored by SwitchControl itself. It does not read the SMS
inbox, and demo messages live in memory only.

## What leaves the device

Nothing, except the requests you explicitly trigger:

- Calls and SMS are handed to Android's telephony stack (or your messaging app).
- Smart-home commands are sent to the Home Assistant server you configured.

The accessibility service reads screen content to highlight and activate
elements. That content is processed in memory and is never stored or
transmitted.

## Permissions

See [PERMISSIONS.md](PERMISSIONS.md). Every permission is optional: the app
explains what stops working when one is denied and never fakes the result.

## Simulated services

Demo devices, demo conversations and practice calls are clearly labelled. They
use no network and no credentials, and they never contact emergency services.

## Deleting your data

- **Settings → Reset settings** restores every preference to its default.
- **Profile → Reset profile** clears the display name and saved phrases.
- **Android Settings → Apps → SwitchControl → Storage → Clear storage**
  removes everything, including the optional Home Assistant token.
- Revoke contacts/SMS/phone permissions at any time in Android settings.

## Recommendations

If you connect Home Assistant, create a restricted, revocable long-lived token
and use HTTPS outside your home network. Cleartext HTTP is permitted only
because many local Home Assistant servers use it; the app warns in the UI.
