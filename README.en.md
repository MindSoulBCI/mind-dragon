# Mind Dragon (意念神龙) for PICO OS 6

Mind Dragon is a spatial wish-making experience for PICO headsets, built with the PICO Spatial SDK 6.1.9 (Kotlin / Jetpack Compose with SpatialUI and PicoTheme). Package: `cn.mindsoul.pico.wishdragon`.

## Core flow

1. Enter a wish in the floating Wish Board window.
2. A 10-second wish countdown starts.
3. Seven Dragon Pearls gather and light up one by one.
4. The blue Divine Dragon appears in your space.

The "brain focus" rule (simulated focus ≥ 70% held for 10 seconds) applies **only** when BCI simulation mode is turned on. Otherwise the plain 10-second countdown is used.

You can drag individual pearls, rotate/scale with two hands, hover to make the pearl dots glow, and enter an immersive summon mode.

## Data and honesty boundaries

- Wishes and likes are stored **locally on the device only**. Sharing to the wish wall is off by default and only makes a wish visible to other accounts on the same device.
- The BCI devices panel and EEG waveforms are **simulated demo data**. The app does not read real EEG and does not imply a connected device.
- Wishes are not uploaded to any cloud service, and the app makes no claim that wishes come true.
- Email sign-in/registration uses the MindSoul forum account service (`https://mindsoul.cn/forum`, appId `wish-dragon`). Guest mode needs no account.

## Requirements

- JDK 21, Android SDK 35, AGP 8.13.2, Kotlin 2.1.20
- PICO Spatial SDK / BOM 6.1.9, arm64-v8a
- PICO OS 6 headset or the PICO emulator (6.2.1 verified)

## Build

Set `ANDROID_HOME`, or create `local.properties` at the repo root with `sdk.dir=...` (not committed). Then:

```sh
chmod +x gradlew
./gradlew assembleDebug testDebugUnitTest
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Language

The app is bilingual (Simplified Chinese / English).

- By default it follows the system language: Chinese systems show Chinese, all other languages show English.
- On the main game board, under the title, a small switch offers **System / 中文 / English**. The choice applies immediately and is remembered across launches.
- User-entered wishes are shown exactly as written and are never translated.

Chinese developer documentation: see `README-开发说明.md`.
