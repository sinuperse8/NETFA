# NETFA — Not Enough Tools for Android

NETFA is a modular Android utility toolbox. It uses an AMOLED-first interface with separate Home, Tools, Display, Access and Settings tabs.

## Target
- Primary device: Samsung Galaxy A26 5G (SM-A266B)
- Minimum Android: API 29 (Android 10)
- Compile SDK: 36
- Kotlin + Jetpack Compose + Material 3

## Build
Open this repository in Android Studio with Android SDK 36 installed, allow Gradle sync, then run the `app` configuration.

## Current features
- Guided first-launch welcome and accent selection
- Pure black AMOLED theme and custom NETFA artwork
- Bottom navigation with Home, Tools, Display, Access and Settings tabs
- Device information cards
- Flashlight control (requests camera permission when needed)
- Shortcuts to Android Wi-Fi, Bluetooth, sound, battery, display, wallpaper and app settings
- In-app AOD-style clock preview with a black screen and keep-screen-awake behavior
- Permission status and shortcuts for notification, overlay and app permissions
- Shizuku app detection and launch/setup shortcut
- Persistent preferences using Preferences DataStore
- Blur disabled by default; strength slider appears only while enabled
- Animation and haptic preference controls
- GitHub Actions debug APK build

## Permissions and elevated access
NETFA requests camera permission only when the flashlight is used and notification permission only on Android versions that require it. Overlay permission is optional and is opened through Android Settings. Shizuku currently has a detection/setup entry point; privileged Shizuku binder operations and root commands are not implemented yet. NETFA never silently grants elevated access.

## AOD overlay compatibility experiment
The `experiment/aod-accessibility-probe` branch adds an opt-in AccessibilityService probe. Enable **NETFA AOD test** in Android Accessibility settings, then lock the device with Samsung AOD enabled. The service attempts to place a transparent clock overlay when it receives `ACTION_SCREEN_OFF`, removes it when the screen wakes, and shifts its position periodically to reduce burn-in risk.

This is strictly a compatibility experiment. Android/Samsung may suppress accessibility overlays while the display is in Doze or hardware AOD, so a successful `addView` call does not prove that pixels are actually rendered on the always-on display. The service does not keep the screen awake, read window content, or request notification access. Disable the accessibility service to stop the experiment.

## Current limitations
The original AOD-style clock is an in-app demo, not a true lock-screen or hardware low-power Always-on Display replacement. It keeps the screen awake and can use more battery. The blur control currently affects a decorative accent glow, not a true backdrop/scroll blur. The plugin API is internal only; arbitrary external code loading is not implemented. Device monitoring, widgets, full Shizuku integration and root support are future work.

## Performance principles
- No continuous polling in the UI shell
- Persist preferences asynchronously
- Use lazy lists and stable state
- Keep blur off by default and restrict it to decorative surfaces
- Avoid expensive full-screen effects and unnecessary recompositions
