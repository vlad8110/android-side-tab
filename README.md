# Android Side Tab

A personal Android edge panel with editable app cards, Favorites, recent apps and notification management. Requires Android 13 or newer. Current version is **2.9-android (code 15)**.

- Four-column Social, Dev tools and Settings groups, with editable names, icons and membership.
- Four Favorites above four Recent Apps. Notifications stays at the far right.
- Drag groups, group apps and Favorites to reorder them. Accessibility actions offer equivalent move, edit and removal controls.
- Notification previews, retained counts, swipe dismissal and inline/custom snoozing.
- A draggable edge handle and an optional lock-screen tab that still requires normal device unlocking.
- Launcher setup in the standalone installer, plus exported activities for hardware-button automations configured separately.

## Build

Install JDK 17, Python 3.9+, zsh, zip, Android SDK platform 36, build-tools 36.0.0 and current SDK command-line tools for lint. Set `ANDROID_SDK_ROOT` and `JAVA_HOME` if needed.

```sh
./build.sh                 # Core automation variant: SocialMenu.apk
./build-standalone.sh      # Recommended installer with app icon: release/SideTab-tablet.apk
./tests/run.sh
```

Both APKs disable debugging and use the version declared in `app/AndroidManifest.xml`. The core variant has no launcher activity; it is opened through its exported activities. The standalone Side Tab app icon always opens setup, where **Open shortcuts** previews the panel without overlay access.

Signing is unchanged: builds use the configured keystore, or the existing ignored local debug key in `.local/`. The owner must supply the original release signing configuration before publishing or distributing updates: `SIDE_TAB_KEYSTORE`, `SIDE_TAB_KEY_ALIAS`, `SIDE_TAB_STORE_PASSWORD` and `SIDE_TAB_KEY_PASSWORD`. Never commit signing keys. Both variants share a package name and must use the same certificate to update one another.

## Backgrounds and privacy

In setup, enable **Match phone wallpaper** to show the current home-screen wallpaper through and around the card. Android draws the wallpaper using [FLAG_SHOW_WALLPAPER](https://developer.android.com/reference/android/view/WindowManager.LayoutParams#FLAG_SHOW_WALLPAPER). It temporarily covers the app underneath. Turn matching off to return to your saved photo or wallpaper colors. Matching is off by default. On Android 13, live wallpapers can also receive touches on the panel while matching is on. Side Tab disables this on Android 14 and newer.

**Choose background** opens Android's image-only photo picker. The app requests no storage or broad media-reading permission. It decodes the selected image off the UI thread, scales it to at most 1024 pixels on its longest side, and stores only that scaled copy in app-private, non-backed-up storage. The original image and its URI are not retained. Saving a photo switches off matching. Cancelling or selecting an unreadable image keeps the previous background and matching preference.

**Remove background** deletes the private copy. With matching off and no image selected, cards use a dark tint derived from `WallpaperManager.getWallpaperColors()`, updating when wallpaper colors change. Devices without wallpaper colors use the solid dark fallback. The app never reads system wallpaper image files. **Solid dark cards** and **Monochrome** override the image/color styling without deleting the selection.

Overlay access enables the floating handle. Notification access lets the card read, retain and dismiss ordinary app alerts. Usage Access supplies recent apps and clears retained counts when apps open. The optional Accessibility service supplies a lock-screen handle; it cannot read screen content, take screenshots, filter keys or perform gestures.

Notification titles and bounded previews stay in private app preferences until the app opens or the user dismisses them. New retained captures are limited to 256 entries. At capacity, additional alerts remain in Android's notification drawer and still contribute to counts; opening apps frees capacity. Previously saved history is preserved. Saves precede Android dismissal, and idle usage polls no longer repeatedly serialize an unchanged ledger.

Snooze supports one hour by swipe, or 30 minutes, two hours, tomorrow at 9 AM and a custom local date/time. Preset options scroll on short screens with Back kept visible; unfinished custom snoozes survive recreation. Android can defer wakeups during deep idle.

Photos/Screenshots automation entries require local scripts and MacroDroid configuration. Source control contains no personal images, phone backups, notification history or private signing material.

## Folders and Recent Apps

Open Social, Dev tools or Settings. Tap the icon beside the folder name to search built-in symbols and installed app icons. The selected icon also appears on the main panel. **Automatic (first app)** returns to the first available app or a plain folder when empty. If an icon app is disabled or removed, the folder uses Automatic until it becomes available again. Tap the name or pencil to rename the folder. Icon choices are independent of membership, badges, folder order and hardware mappings.

Enable **Recent apps access** in setup. The panel shows up to four distinct launchable apps from the last seven days, newest first. Tap **Recent Apps** for up to eight. Both views refresh when opened. Side Tab, the home launcher, System UI, Bumble, Tinder, Plenty of Fish and BLK are excluded. Revoking Usage Access hides history when the panel resumes.

## Settings backup

Choose **Back up settings** in setup to save a JSON file through Android Files. It includes the three folders, their names, icons, ordered app choices, folder order, four Favorites, appearance switches and handle position. The file is unencrypted and can reveal which apps you use. Store it privately.

Choose **Restore settings**, select a trusted backup and confirm replacement. Side Tab validates the format, version and values before offering to restore. Apps missing on the new device stay in the saved choices until installed. Background photos, notification data, recent history, permissions, service activation and automation scripts are excluded. Re-select a photo and grant permissions separately on a new device. Restoring leaves any existing private photo on the device.

## Verification

Use disposable emulators only. The runner clears app data and installs a test-only package using MacroDroid's package name; it refuses physical-device serials. The notification fixture posts real Android alerts. The macro fixture makes dispatch resolvable while the instrumentation checks the actual outgoing intent; it does not run personal macros.

```sh
./build.sh
./build-standalone.sh
./checks/build.sh
./checks/fixtures/build.sh
./tests/run.sh
./tools/lint.sh
python3 checks/run.py --serial emulator-5580
python3 checks/run.py --serial emulator-5582
python3 checks/run.py --serial emulator-5580 --landscape --only SnoozeLayoutCheck NotificationPreviewCheck NavigationCheck WallpaperCheck PhotoPickerFlowCheck FolderIconCheck SettingsBackupCheck RecentFlowCheck InlineSnoozeCheck CustomSnoozeCheck
python3 checks/run.py --serial emulator-5582 --landscape --only SnoozeLayoutCheck NotificationPreviewCheck NavigationCheck WallpaperCheck PhotoPickerFlowCheck FolderIconCheck SettingsBackupCheck RecentFlowCheck InlineSnoozeCheck CustomSnoozeCheck
```

The full suite has ten JVM test programs and 24 instrumentation entries. The runner resets permissions/state per entry and rebinds the listener after instrumentation restarts the process. Checks cover real notification capture/retention/snoozing, capacity overflow, navigation, native drag, accessibility actions, layout, style overrides, real photo-picker cancellation/selection and background persistence across process restart after deleting the original image. They also cover system wallpaper rendering and changes, folder icons, settings backup and restore, and actual recent-app launches with Usage Access off and on.

Results are written to ignored `checks/build/results/`; lint reports go to `build/reports/lint/`. Lint treats warnings as errors. The narrow exceptions are documented uses of SDK 36, user-enabled Usage Access, third-party icon resource lookup, and a GestureDetector that already calls `performClick`. The SDK-only photo picker uses the native Activity result callbacks; their deprecation is suppressed locally instead of adding AndroidX solely for that wrapper. Drawable's required deprecated `getOpacity` override is also localized.

Emulator checks do not certify physical-device power policies, the owner's production certificate, real MacroDroid scripts or hardware-button triggers. The AINOTE 2 project is maintained separately.

## Button mappings and navigation

Configure MacroDroid's Launch Activity action with package `dev.vlad.socialmenu`:

| Card | Activity |
| --- | --- |
| Social | `dev.vlad.socialmenu.MenuActivity` |
| Dev tools | `dev.vlad.socialmenu.DevMenuActivity` |
| Settings | `dev.vlad.socialmenu.SettingsMenuActivity` |
| Notifications | `dev.vlad.socialmenu.NotificationsMenuActivity` |

Renaming a group preserves its component and stored membership. MacroDroid owns the hold/double-press trigger; the APK does not intercept hardware keys. Back returns from groups/history/notifications to the main panel, cancels app picking, or steps out of snooze editing. Back on the main panel and outside taps close the panel. Launching an app closes the cards.

See [release notes](CHANGELOG.md) for version history.
