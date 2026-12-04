# NEON RUSH

A bite-sized neon arcade survival game for Android. Steer your ship through an endless field of hazards, scoop up energy orbs, finish collection missions, and beat your personal best. Built with native Android APIs; no account, ads, network, or permissions required.

## Gameplay
- Drag anywhere across the playfield to steer left and right.
- Avoid pink hazard blocks. You have three hearts.
- Collect cyan energy orbs for points and combo bonuses.
- Complete orb missions for a 100-point bonus.
- Survive longer as the pace and spawn rate ramp up.
- Pause at any time with the top-right control. Restart after a run or return home.
- Toggle sound on the home screen. Best score and sound preference are saved on-device.

## Features
- Responsive portrait canvas rendering with animated starfield, neon glows, particles, and screen shake.
- Endless survival scoring, escalating difficulty, three-hit health, orb combos, and rotating collection goals.
- Home, help, pause, game-over, and personal-best screens.
- Offline-first, lightweight Java implementation with no third-party runtime dependencies.

## Technology
- Java and native Android View / Canvas
- Android Gradle Plugin 8.7.3, Gradle 8.9, JDK 17
- Minimum Android 6.0 (API 23); target API 35

## Build locally
Install JDK 17 and Android SDK Platform 35, then run:
```bash
gradle assembleRelease
gradle test
```
APK output: app/build/outputs/apk/release/app-release.apk. Without a production signing configuration, the release build uses the default debug signing configuration; suitable for installation/testing, not a Play Store production identity.

## Install
Open the APK on your device and allow installs from your chosen file manager if prompted. Or use:
```bash
adb install -r app/build/outputs/apk/release/app-release.apk
```

## Downloads and automation
- [GitHub Releases](https://github.com/SacVarg/Game1/releases)
- [GitHub Actions](https://github.com/SacVarg/Game1/actions)

Pushes to main and manual dispatches run tests and build the release APK. The APK is uploaded as a workflow artifact. Pushing a version tag such as v1.0.0 additionally creates a GitHub Release and attaches the APK.

## Screenshots
Add screenshots captured from an emulator or device here.
