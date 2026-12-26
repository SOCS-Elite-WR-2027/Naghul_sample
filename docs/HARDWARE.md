# Hardware integration

SwitchControl is designed around one rule: **only claim what the hardware can actually do.**

## What works today

| Hardware | Connection | How it reaches SwitchControl |
|---|---|---|
| Commercial accessibility switch | Bluetooth HID keyboard | Key events (configurable key) |
| Commercial accessibility switch | USB / OTG keyboard | Key events |
| Keyboard | Built-in, USB or Bluetooth | Key events |
| Gamepad / adaptive controller | Bluetooth or USB | Button key events |
| Breath switch with HID output | Bluetooth/USB | Key events |
| Head-tap switch with HID output | Bluetooth/USB | Key events |

Most commercial switches emulate a keyboard. That is why SwitchControl listens for key events and lets you map any key.

### Pairing and testing
1. Pair the switch in Android **Settings → Connected devices** (or connect USB/OTG).
2. SwitchControl → Settings → Switch input.
3. Press **Detect key** and activate the switch. The key and label are saved.
4. Adjust **Debounce** if one press registers twice.
5. The connected-device list shows keyboards/gamepads Android reports.

## What the phone cannot do

- Detect breath pressure or head taps without external hardware. There is no such sensor API for apps.
- Read a proprietary Bluetooth switch protocol without the vendor SDK.
- Receive input from a device Android has not paired or exposed as HID/accessibility input.

The UI states this on the input screens instead of pretending the feature exists.

## Adding a vendor SDK

Implement `AssistiveInputSource` (in `input/AssistiveInputSource.kt`) and register it:

```kotlin
class MyBreathSwitch(context: Context) : AssistiveInputSource {
    override val id = "vendor.breath"
    override val label = "Breath switch"
    override val isConnected: StateFlow<Boolean> = ...
    override fun start(onCommand: (SwitchCommand) -> Unit) { ... }
    override fun stop() { ... }
}
```

Forward activations as `SwitchCommand.Select` (or `Next`/`Previous` for a multi-function switch). Everything downstream (in-app scanning, cross-app scanning, debounce-independent behaviour) already listens to `SwitchInputRouter`, so no other code changes are needed.

## Scanning behaviour worth knowing

- **Automatic**: the highlight moves on a timer; the switch selects.
- **Manual**: a short press moves; a long press (700 ms) selects.
- **Sequential** strategy: one option at a time.
- **Row-column** strategy: first a row is highlighted, a press locks it, then an item inside it is highlighted. Fewer presses on big grids.
- In-app scanning and cross-app scanning never both handle the same press; the accessibility scanner stands aside while an in-app scanner is active.

## Testing on an emulator

An emulator can simulate a switch with a hardware keyboard: press the configured key (Space by default) while scanning. Real Bluetooth pairing, call/SMS delivery and the overlay in other apps must be verified on a physical device.
