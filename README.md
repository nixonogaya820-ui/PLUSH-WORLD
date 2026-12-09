# PLUSH WORLD

**Your Device. Your Style. Your Language.**

A cross-device plush-theme project focused on soft, raised, visible fur-inspired styling.

## Live preview
https://plush-world.nixonogaya820.workers.dev

## Current implementation
- Browser prototype with five selectable palettes and plush-styled chat, keyboard and icons.
- Android Kotlin/Jetpack Compose app foundation.
- Initial Android input-method keyboard service with soft raised key styling.
- Shared theme tokens in `theme-engine/theme-tokens.json`.

## Android build
Open the `android/` folder in Android Studio and let Gradle sync. Build and test on an Android device or emulator. The keyboard must be enabled by the user in Android Settings > Languages & input > On-screen keyboard.

## Platform limitations
A normal app cannot force every third-party app to render custom fur textures. PLUSH WORLD can style its own launcher, keyboard, wallpapers and widgets, and use manufacturer-supported theme APIs where available. Windows can customize supported desktop elements but cannot physically change a hardware keyboard.

## Project structure
- `prototype/` — browser preview
- `android/` — Android app and keyboard foundation
- `theme-engine/` — shared theme tokens and palettes

## Status
Early development foundation. An APK has not yet been built or device-tested.
