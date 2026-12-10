# NETFA — Not Enough Tools for Android

NETFA is a modular Android utility toolbox. Phase 1 establishes the app shell, guided onboarding, AMOLED-first theme, persistent preferences, optional blur controls, animation settings, and an internal plugin foundation.

## Target
- Primary device: Samsung Galaxy A26 5G (SM-A266B)
- Minimum Android: API 29 (Android 10)
- Compile SDK: 36
- Kotlin + Jetpack Compose + Material 3

## Build
Open this repository in Android Studio with Android SDK 36 installed, allow Gradle sync, then run the `app` configuration.

## Phase 1
- Guided first-launch welcome and accent selection
- Pure black AMOLED theme
- Persistent settings using Preferences DataStore
- Blur disabled by default; strength slider appears only while enabled
- Animation toggle wired to onboarding transition
- Internal plugin interface and registry
- GitHub Actions debug APK build

## Performance principles
- No continuous polling in the UI shell
- Persist preferences asynchronously
- Use lazy lists and stable state
- Keep blur off by default and restrict it to decorative surfaces
- Avoid expensive full-screen effects and unnecessary recompositions

## Current limitations
The blur control currently affects a decorative accent glow, not a true backdrop/scroll blur. This is deliberate until a suitable implementation can be benchmarked on the A26. The plugin API is internal only; arbitrary external code loading is not implemented. Shizuku, root, widgets and device monitoring arrive in later phases.

This is an initial source scaffold. CI must pass before treating a build as verified.
