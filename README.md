# Android Side Tab

A personal Android edge panel with editable app cards, recent apps and notification management. Requires Android 13 or newer.

- Editable Social, Dev tools and Settings cards with renamed headings and rearrangeable app icons.
- Notification previews and retained counts, with swipe dismissal and inline snoozing.
- A draggable edge handle, recent-app shortcuts and an optional lock-screen tab.
- Standalone setup/launcher variant, plus exported activities for separately configured hardware-button automations.

## Build

Install JDK 17, Python 3, zsh, zip, Android SDK platform 36 and build-tools 36.0.0. Set `ANDROID_SDK_ROOT` and `JAVA_HOME` if needed.

```sh
./build.sh                 # Core activity/automation variant: SocialMenu.apk
./build-standalone.sh      # Standalone installer: release/SideTab-tablet.apk
./tests/run.sh
```

The core variant has no launcher activity; it is opened by the exported activities or a separately configured automation. The standalone variant adds the Side Tab setup screen.

Builds generate a local debug key in ignored `.local/`. To update an existing installation, set `SIDE_TAB_KEYSTORE`, `SIDE_TAB_KEY_ALIAS`, `SIDE_TAB_STORE_PASSWORD`, and `SIDE_TAB_KEY_PASSWORD` to its original signing configuration. Never commit signing keys.

## Permissions and behavior

Overlay access enables the tab. Notification access allows the notification card to read and dismiss ordinary app alerts. Usage Access supplies recent apps and clears custom counts when an app opens. The optional Accessibility service supplies the lock-screen handle without bypassing device unlocking.

Snooze supports one hour by swipe, or 30 minutes, two hours, tomorrow at 9 AM and a custom date/time through the card. Android may briefly display an alert before dismissal and may defer wakeups during deep idle.

The core variant can read the system wallpaper after the optional storage permission is granted. A neutral fallback is bundled; personal wallpaper images and device-specific automation backups are not included. Photos/Screenshots automation entries require separate local scripts and MacroDroid configuration.

## Verification

`./checks/build.sh` builds the instrumentation sources after the core build. Use a dedicated emulator or test device; some integration tests need separately installed notification fixtures, notification/usage permissions, or particular apps. The JVM tests cover app availability/order, edge geometry, notification counts, retention/snoozes and recent-app ordering.

This repository contains source and test code, not account credentials, personal screenshots, phone backups, notification history or private signing material.
