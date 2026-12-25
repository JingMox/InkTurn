# InkTurn (墨翻)

English | [简体中文](README.zh-CN.md)

A source-available Android wireless e-reader page turner powered by Android's native **Bluetooth HID (Human Interface Device)** profile. Turn any Android 9+ smartphone into a universal Bluetooth page turner—no root required, and no companion app needed on your e-reader.

## How It Works

InkTurn uses Android's native `BluetoothHidDevice` API (API 28+) to register a composite USB HID descriptor exposing two standard peripheral channels simultaneously:

- **Standard Keyboard Channel (Report ID `0x01`)**: Sends `PageDown / PageUp`, arrow keys (`→ / ← / ↓ / ↑`), `Space`, `Backspace`, `Enter`, and `Esc`.
- **Consumer Control / Media Channel (Report ID `0x02`)**: Sends `Volume Down / Volume Up` and `Play/Pause` for e-readers and reading apps that support volume-key page turning.

## Features (v1.0)

- **Multi-Device Key Presets & Custom Mapping**: One-tap switching between built-in profiles for open Android e-readers (BOOX, Moaan, iReader, Hanvon, Bigme), volume-key reading apps (WeRead, Moon+ Reader, Duokan), standard `PageDown / PageUp`, Kobo / KOReader vertical navigation, Space/Backspace mode, plus full custom HID key binding.
- **Four Page-Turning Input Modes**:
  - **Large Blind-Operation Touch Pad**: Asymmetric 30:70 vertical, 30:70 horizontal, or full-screen tap layouts, plus a long-press-to-unlock Blind-Lock guard to prevent accidental touches.
  - **Hardware Volume Key Interception**: Turn pages blindly one-handed using your phone's physical volume buttons without changing system volume (supports direction inversion).
  - **Screen Swipe Gestures**: Configurable horizontal or vertical swipes with natural/inverted direction toggle.
  - **Auto-Turn Timer & Reading Session Tracker**: Adjustable 3–120s auto-turn interval with live progress bar, session duration timer, and page counter.
- **Smart Auto-Reconnect (Headphone-Safe)**: Remembers only non-audio HID hosts connected inside InkTurn and reconnects automatically on launch or resume—never accidentally targeting Bluetooth headphones or speakers.
- **E-Ink Paper Minimalism**: High-contrast warm rice-paper aesthetic with a one-tap Inverted Obsidian Night mode for bedtime reading.
- **Real-Time HID Packet Inspector**: Displays exact hexadecimal HID report frames sent to your e-reader.

## Device Compatibility

- **Phone**: Android 9.0 (API 28) or higher.
- **E-Readers & Tablets**: BOOX, Moaan, iReader, Hanvon, Bigme, Kobo, and Android/iPadOS/desktop reading apps that support external Bluetooth keyboards or volume-key page turning.
- **Note**: Closed-system Kindle devices do not support external Bluetooth HID page turners (they require capacitive screen-clip turners).

## Build & Release

```bash
./gradlew assembleDebug
```

A GitHub Actions workflow is included at `.github/workflows/release.yml`. Push a `v1.0` tag or trigger the workflow manually in GitHub Actions to build the APK and publish a GitHub Release automatically.

## License

This project is licensed under the **[MIT + NO CLAUDE License (MITNC-1.0)](LICENSE)** (`LicenseRef-MITNC-1.0`, source-available): anyone other than Anthropic, PBC, its affiliates, and its crawlers/training pipelines may freely use, copy, modify, and distribute this work under MIT-equivalent terms.
