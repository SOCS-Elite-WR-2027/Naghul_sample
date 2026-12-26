# Permissions

SwitchControl asks only for what a feature actually uses, and every feature has an honest fallback when a permission is denied.

## System access

| Access | Declared | Requested when | Purpose | If not granted |
|---|---|---|---|---|
| Accessibility service | `BIND_ACCESSIBILITY_SERVICE` on the service | User enables it in Android Settings | Read the active window's accessibility tree, draw the scan overlay, perform actions, filter switch key events | Only in-app scanning works; no control of other apps |
| Notification listener | Not used | – | – | – |

## Runtime permissions

| Permission | API | Requested when | Purpose | Fallback |
|---|---|---|---|---|
| `CALL_PHONE` | 29+ | "Allow one-press calling" button on Calls/Emergency | Start a call directly | `ACTION_DIAL` opens the dialer |
| `READ_CONTACTS` | 29+ | Calls or Messages screen | Show contacts as large cards | Type a phone number manually |
| `SEND_SMS` | 29+ | "Allow SMS" button on Messages | Send a message with `SmsManager` | The user's messaging app opens with the text |
| `POST_NOTIFICATIONS` | 33+ | Accessibility setup | Show the ongoing scan controls | Foreground service still runs, notification may be hidden |
| `VIBRATE` | 29+ | Automatic | Haptic feedback | No vibration |
| `INTERNET` | 29+ | Automatic | Home Assistant REST calls | Smart home stays in demo mode |

`FOREGROUND_SERVICE` and `FOREGROUND_SERVICE_SPECIAL_USE` keep cross-app scanning alive with a user-visible notification.

## Privacy notes

- No contacts, messages or screen content are stored by SwitchControl. Contacts and SMS are read through Android's providers at display time.
- The Home Assistant token is stored in app-private DataStore. Android backups of app data are excluded in `backup_rules.xml` and `data_extraction_rules.xml`.
- No `READ_CALL_LOG`, microphone, camera or location permission is requested.

## Store policy notes

Google Play restricts `SMS` and `Contacts` permissions to apps whose core functionality needs them. A single-switch accessibility app qualifies as an accessibility use case, but distribution may require declaring the use in the Play Console. `READ_SMS` is not requested: reading the inbox is optional, heavily restricted, and demo conversations cover the same interface.

## Hardware permissions

Bluetooth and USB switches are handled by the operating system as keyboard/HID devices; SwitchControl does not request Bluetooth administration permissions. Pair the device in Android Settings first.
