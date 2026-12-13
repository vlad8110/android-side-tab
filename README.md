# Android Side Tab

A personal Android edge panel with editable app cards, recent apps and notification management. Requires Android 13 or newer.

- Renamable Social, Dev tools and Settings cards, using their first available app as the group icon (a folder when empty).
- Four Favorites above four Recent Apps; Notifications stays at the far right.
- Compact fixed-size four-column cards, smaller icons, single-line truncated names and Back navigation.
- Empty group slots show +; app selection stays inside the same panel.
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

Version 2.0 regular Android uses the phone wallpaper, including automatic updates after wallpaper changes. Wallpaper access is optional and explained in setup; without permission a neutral background is used. The AINOTE 2 project is maintained separately.

Builds generate a local debug key in ignored `.local/`. To update an existing installation, set `SIDE_TAB_KEYSTORE`, `SIDE_TAB_KEY_ALIAS`, `SIDE_TAB_STORE_PASSWORD`, and `SIDE_TAB_KEY_PASSWORD` to its original signing configuration. Never commit signing keys.

## Permissions and behavior

Overlay access enables the tab. Notification access allows the notification card to read and dismiss ordinary app alerts. Usage Access supplies recent apps and clears custom counts when an app opens. The optional Accessibility service supplies the lock-screen handle without bypassing device unlocking.

Snooze supports one hour by swipe, or 30 minutes, two hours, tomorrow at 9 AM and a custom date/time through the card. Android may briefly display an alert before dismissal and may defer wakeups during deep idle.

Both variants can read the system wallpaper after the optional storage permission is granted. A neutral fallback is bundled; personal wallpaper images and device-specific automation backups are not included. Photos/Screenshots automation entries require separate local scripts and MacroDroid configuration.

## Verification

`./checks/build.sh` builds the instrumentation sources after the core build. Use a dedicated emulator or test device; some integration tests need separately installed notification fixtures, notification/usage permissions, or particular apps. The JVM tests cover app availability/order, edge geometry, notification counts, retention/snoozes and recent-app ordering.

This repository contains source and test code, not account credentials, personal screenshots, phone backups, notification history or private signing material.

## Button mappings

Use MacroDroid's Launch Activity action with package `dev.vlad.socialmenu` and one of these exported components. Existing mappings remain valid after a group is renamed:

| Card | Activity |
| --- | --- |
| Social | `dev.vlad.socialmenu.MenuActivity` |
| Dev tools | `dev.vlad.socialmenu.DevMenuActivity` |
| Settings | `dev.vlad.socialmenu.SettingsMenuActivity` |
| Notifications | `dev.vlad.socialmenu.NotificationsMenuActivity` |

MacroDroid configures the trigger (hold, double press or another supported action). The APK does not itself intercept hardware keys.

## Version 2.0 navigation

Back from a group, recent history or notification list opens the main panel. Back from the picker cancels selection; Back inside notification snoozing steps through the existing snooze screens. Back on the main panel or a tap outside closes the panel. Launching an app closes all cards. Group cards preserve their stored membership and ordering; new Favorites are stored separately.

Run `DragOrderCheck`, `NavigationCheck`, `NavigationEdgesCheck`, `CardRenameCheck`, `WallpaperCheck`, `InlineSnoozeCheck`, `CustomSnoozeCheck` and `CardFlowCheck` on a dedicated emulator. Live notification checks need the notification fixture, listener/usage permissions and a listener rebind after instrumentation restarts the app. Some older tablet-layout checks describe the superseded 1.4 tablet UI.

### Verification on December 12, 2026

Built and signature-verified version 2.0 (code 6), and upgraded a dedicated emulator from the signed 1.4 tablet APK. The existing signing certificate is retained; no signing material is in Git.

Passed nine JVM checks plus emulator navigation in portrait and landscape, same-size cards/picker, five Favorites and five Recents, Back/outside dismissal, group renaming, first-app/folder fallback icons, picker recreation, app-launch closure, four exported hardware entry points, automatic wallpaper refresh, inline/custom snooze, live notification capture, pull-down removal and app-open badge clearing. Wallpaper reads were verified with ordinary app permissions after dropping test-only shell privileges. The notification service and ledger implementations were preserved.

Hardware button triggers still require MacroDroid configuration on each device. Icon rendering preserves the existing monochrome/Lawnicons styling; private per-app overrides made inside a third-party launcher may not be exposed by Android. Physical device policies can differ from the Android 15 emulator.

Version 2.1 replaces the unused fourth top-row spacer with an independent editable Folder. Add apps with +, rename the title, and use Back to return; Social, Dev tools, Settings and Favorites retain their existing preference keys.

Version 2.2 uses four icons per row, four Favorites and four Recent Apps, and removes the extra Folder and main Side Tab heading. Cards are capped at 360 × 400 dp and retain shared dimensions, Back and outside-tap dismissal. The fifth favorite slot and removed folder preferences remain stored for recovery; they are not displayed or deleted.

Version 2.3 applies the approved smoked-glass design: wallpaper under a translucent charcoal tint, a finer slate border, soft icon surfaces, muted section headings, and a red notification badge. Four-column navigation, compact dimensions, stored app choices and notification handling remain unchanged. Empty slots add apps; the group header's edit control renames the group and becomes the remove target while dragging an app.

Version 2.4 darkens only the wallpaper surface with a 90% black overlay. App icon rendering, bright text, badges and navigation remain unchanged.

Version 2.5 shows the phone wallpaper with only a 20% neutral black tint. Borders, dividers, headings and placeholder surfaces use neutral grays instead of green-tinted colors; app icons stay unchanged. Wallpaper access in setup is required to read the current phone wallpaper.

Version 2.6: hold and drag the three group icons to rearrange them; Notifications stays at the far right. Hold and drag Favorites onto another favorite or an empty slot. Both orders persist independently. Rename a group inside its card; use the edit control beside Favorites to change or remove an app. Button mappings and notification handling are unchanged.

Version 2.7 fits four full notification rows into the actual available card height before scrolling. Row sizing uses the exact pixel budget so fractional display density and font settings cannot incorrectly reduce the viewport to three rows.
