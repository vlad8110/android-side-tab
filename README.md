# Android Side Tab

Side Tab puts your app folders, Favorites, recent apps and notifications on the right edge of your screen. On a Samsung Galaxy Z Fold, you can move the handle down to thumb height on the cover or inner screen. On a large Android phone or tablet, you can open a reading folder or snooze an alert while the page you were reading stays visible.

**Android 13 or newer · Version 2.19-android (25)**

| Galaxy Z Fold · dark cards | Tablet · E Ink mode |
| --- | --- |
| <img src="docs/images/fold-shortcuts.png" width="300" alt="Dark phone card with app folders, Favorites, Recent Apps and a notification count on the bell"> | <img src="docs/images/tablet-shortcuts.png" width="300" alt="White tablet card with a handle on its left, reading and file folders, Favorites and recent apps"> |

## First setup on a sideloaded installation

1. Install the standalone **SideTab-tablet.apk** and open **Side Tab** from its app icon. This installer works on phones and tablets. To build it yourself, see [Build](#build).
2. For notification management, tap **Notification access** and select **Side Tab notifications**. If Android shows a **Restricted setting** message, acknowledge it and return to Side Tab. Scroll down and tap **App settings** to open Android’s **App info** page. You can also reach it from **Android Settings → Apps → Side Tab**.
3. On **App info**, open the **⋮** menu in the upper-right corner and choose **Allow restricted settings**. Confirm if Android asks. Do this only for an APK whose source you trust. If Android already lets you grant notification access, go straight to step 4. Menu wording varies by device. [Android’s restricted settings guide](https://support.google.com/android/answer/12623953?hl=en)
4. Return to **Side Tab → Notification access → Side Tab notifications** and enable access. This is the step that lets Side Tab read and manage alerts. For the optional lock-screen handle, use **Lock-screen tab → Side Tab on lock screen** and enable that service separately.

| In Side Tab setup | On Android’s App info page |
| --- | --- |
| <img src="docs/images/app-settings.png" width="380" alt="The App settings button circled near the bottom of Side Tab setup"> | <img src="docs/images/allow-restricted-settings.png" width="380" alt="Side Tab App info with the three-dot menu open and an arrow pointing to Allow restricted settings"> |

### Start the tab

| In Side Tab setup | What to do |
| --- | --- |
| **Display over other apps** | Allow Side Tab to appear on top, then return and tap **Start side tab**. Drag the handle up or down the right edge and tap it to open the drawer. |
| **Recent apps access** | Enable Usage Access to show recently opened apps and clear retained alert counts when you open their apps elsewhere. |
| **Keep current app visible** | Leave this on for a floating drawer over your current app. Tap the attached handle again to slide it closed. |
| **Running indicator** | Allow Side Tab to show its own running notification if you want it. **Notification access**, above, controls alerts from other apps. |

To try the layout before granting overlay access, tap **Open shortcuts** in setup. The app icon always takes you back to setup.

## Navigate on a Fold or tablet

- **From the main card**, tap a folder, a Favorite or a recent app. Swipe left across the card to see Notifications. Swipe right to close. If you have more folders than fit across the top, swipe the folder strip to browse them.
- **Inside a folder**, tap **+ Add app** to fill a slot. Tap the folder icon to change its symbol and tap the name or pencil to rename it. Swipe right to return to the main card. To make a folder like **Read** below, choose **Add app folder** in setup.
- **For frequent switches**, pin up to four Favorites or tap **Recent Apps** to expand the four visible recents to as many as eight. Hold and drag folders or Favorites to put the ones you use most near your thumb.

<img src="docs/images/reading-folder.png" width="320" alt="An E Ink folder named Read with Kindle, Play Books, Libby and empty Add app slots">

## Manage notifications from the edge

With notification access enabled, Side Tab groups ordinary alerts by app. It saves a short preview on the device and clears the captured alert from Android’s notification shade. Calls, alarms and ongoing notifications stay in the shade. Each row shows an app’s count and latest available preview.

<img src="docs/images/notification-card.png" width="350" alt="Notifications card showing one Drive upload alert with a preview and the dismiss and snooze gesture hint">

| On the Notifications card | Result |
| --- | --- |
| Tap an app’s row | Open that app and clear its retained count. |
| Swipe the row left | Dismiss that app’s waiting alerts. |
| Swipe the row right | Snooze that app’s waiting alerts for one hour. |
| Hold the row | Choose **30 minutes**, **2 hours**, **Tomorrow at 9 AM** or **Custom time**. |
| Swipe right across the header | Close the card without acting on a row. |

By default, tapping the edge handle takes you straight to Notifications when alerts are waiting. Turn off **Open Notifications when alerts are waiting** in setup if you prefer to open your shortcuts first. You can still tap the bell or swipe left to reach alerts.

## E Ink mode

Open **Side Tab → Card backgrounds → E Ink mode**. The white paper background, dark text, black borders and monochrome icons follow the recommended palette from the [AINOTE 2 Side Tab project](https://github.com/vlad8110/ainote2-side-tab). The palette applies to setup, the handle and the cards. It works on a Fold’s color display as well as on tablets. Turn it off to return to your saved photo, wallpaper match or dark cards.

<img src="docs/images/e-ink-settings.png" width="380" alt="Side Tab setup showing notification access, recent apps access and the enabled Keep current app visible and E Ink mode switches">

## Privacy

**The developer collects no data.** Side Tab runs on your device, has no Internet permission and sends no analytics. Notification access lets it read alert titles and previews. It keeps bounded previews in private app storage so you can read, dismiss or snooze them. The photo picker grants access to the image you choose, and Side Tab keeps a scaled private copy. **Back up settings** writes only when you choose a destination. The exported file includes settings and app choices and excludes notification history, recent activity and photos.

## Wallpaper and display options

**Keep current app visible** is on by default. Tap the right-edge handle to slide the shortcut drawer over the current app. The handle moves with the drawer at your chosen height. Tap it again to slide the drawer back into the edge. Folder navigation, pickers and Notifications use the same overlay window. Back or a tap outside the main card closes it. The underlying activity can remain resumed. Apps that restrict overlays or pause when they lose input focus may behave differently. Selecting an app shortcut deliberately switches apps.

Turn **Keep current app visible** off for the full-screen backdrop. **Open shortcuts** in setup always previews this layout. The background fills the window with soft navy and burgundy shading, while the card stays clear of the system bars and display cutout. This mode covers the current app and can pause it. The running-tab notification opens the floating card.

**Match phone wallpaper** checks the active home wallpaper when a card opens, the display configuration changes, or Android reports a wallpaper color change. On a floating card it fits the complete shared image to the card. Fold Wallpapers 2.1 supplies inner and cover artwork for both orientations. Other wallpapers usually share only colors. In that case the card blends the primary and secondary colors, uses one tint for a single color, or stays dark if Android provides neither. Setup shows which source is active. Matching bypasses the saved photo without replacing it.

A live wallpaper can opt in by declaring service metadata named `dev.vlad.socialmenu.artwork` pointing to an Android array of bitmap drawable references. Side Tab checks the active service via [WallpaperManager.getWallpaperInfo()](https://developer.android.com/reference/android/app/WallpaperManager#getWallpaperInfo()), selects the closest display aspect ratio from up to eight entries, and keeps a downsampled image in memory. The floating card does not mirror animations or read private wallpaper files.

In full-screen mode matching displays one continuous wallpaper across the screen, with a darker layer behind the controls. Android determines the crop for the display and orientation using [FLAG_SHOW_WALLPAPER](https://developer.android.com/reference/android/view/WindowManager.LayoutParams#FLAG_SHOW_WALLPAPER). Turn matching off to return to your saved photo or the dark default. Matching is off by default. On Android 13, live wallpapers can receive panel touches in full-screen matching mode. Side Tab disables this on Android 14 and newer.

**Match phone wallpaper** and **Solid dark cards** are mutually exclusive. Turning either on turns the other off. Turn both off to use your saved photo or the dark default. If an older installation or backup has both on, Side Tab keeps Solid dark cards because that was the visible style. **Monochrome** independently hides the background without deleting your photo.

**Choose background** opens Android's image-only photo picker. The app requests no storage or broad media-reading permission. It decodes the selected image off the UI thread, scales it to at most 1024 pixels on its longest side, and stores only that scaled copy in app-private, non-backed-up storage. The original image and its URI are not retained. Saving a photo switches off matching and solid dark. Cancelling or selecting an unreadable image keeps the previous photo and settings.

**Remove background** deletes the private copy. With both switches off and no image selected, the near-black card keeps a faint tint derived from `WallpaperManager.getWallpaperColors()`, updating when wallpaper colors change. When colors are unavailable the card stays neutral. The app never reads system wallpaper image files.

The optional Accessibility service supplies the lock-screen handle. Its configuration disables screen-content access, screenshots, key filtering and gestures. Opening a card from the lock screen requires your normal device unlock.

Notification titles and bounded previews stay in private app preferences until the app opens or the user dismisses them. New retained captures are limited to 256 entries. At capacity, additional alerts remain in Android's notification drawer and still contribute to counts; opening apps frees capacity. Previously saved history is preserved. Saves precede Android dismissal, and idle usage polls no longer repeatedly serialize an unchanged ledger.

Snooze supports one hour by swipe, or 30 minutes, two hours, tomorrow at 9 AM and a custom local date/time. Preset options scroll on short screens with Back kept visible; unfinished custom snoozes survive recreation. Android can defer wakeups during deep idle.

Photos/Screenshots automation entries require local scripts and MacroDroid configuration.

## Folders and Recent Apps

Open Social, Dev tools or Settings. Tap the icon beside the folder name to search built-in symbols and installed app icons. The selected icon also appears on the main panel. **Automatic (first app)** returns to the first available app or a plain folder when empty. If an icon app is disabled or removed, the folder uses Automatic until it becomes available again. Tap the name or pencil to rename the folder. Icon choices are independent of membership, badges, folder order and hardware mappings.

Enable **Recent apps access** in setup. The panel shows up to four distinct launchable apps from the last seven days, newest first. Tap **Recent Apps** for up to eight. Both views refresh when opened. Side Tab, the home launcher, System UI, Bumble, Tinder, Plenty of Fish and BLK are excluded. Revoking Usage Access hides history when the panel resumes.

## Settings backup

Choose **Back up settings** in setup to save a JSON file through Android Files. It includes built-in and custom folders, their names, icons, ordered app choices, folder order, four Favorites, appearance switches and handle position. The file is unencrypted and can reveal which apps you use. Store it privately. This release writes backup format 5 and also reads formats 1 through 4. Older backups default to keeping the current app visible.

Choose **Restore settings**, select a trusted backup and confirm replacement. Side Tab validates the format, version and values before offering to restore. Apps missing on the new device stay in the saved choices until installed. Background photos, notification data, recent history, permissions, service activation and automation scripts are excluded. Re-select a photo and grant permissions separately on a new device. Restoring leaves any existing private photo on the device.

## Build

Install JDK 17, Python 3.9+, zsh, zip, Android SDK platform 36, build-tools 36.0.0 and current SDK command-line tools for lint. Set `ANDROID_SDK_ROOT` and `JAVA_HOME` if needed.

```sh
./build.sh                 # Core automation variant: SocialMenu.apk
./build-standalone.sh      # Recommended installer with app icon: release/SideTab-tablet.apk
./tests/run.sh
```

Both APKs disable debugging and use the version declared in `app/AndroidManifest.xml`. The core variant has no launcher activity; it is opened through its exported activities. The standalone Side Tab app icon always opens setup, where **Open shortcuts** previews the panel without overlay access.

Signing is unchanged: builds use the configured keystore, or the existing ignored local debug key in `.local/`. The owner must supply the original release signing configuration before publishing or distributing updates: `SIDE_TAB_KEYSTORE`, `SIDE_TAB_KEY_ALIAS`, `SIDE_TAB_STORE_PASSWORD` and `SIDE_TAB_KEY_PASSWORD`. Never commit signing keys. Both variants share a package name and must use the same certificate to update one another.

## Verification

Use disposable emulators only. The runner clears app data and installs a test-only package using MacroDroid's package name; it refuses physical-device serials. The notification fixture posts real Android alerts. The macro fixture makes dispatch resolvable while the instrumentation checks the actual outgoing intent; it does not run personal macros.

```sh
./build.sh
./build-standalone.sh
./checks/build.sh
./checks/fixtures/build.sh
./tests/run.sh
./tools/lint.sh
for serial in emulator-5580 emulator-5582; do
  python3 checks/run.py --serial "$serial"
  python3 checks/run.py --serial "$serial" --portrait --only CardMotionCheck SettingsBackupCheck ForegroundAppCheck WallpaperCheck FloatingWallpaperCheck NavigationCheck PhotoPickerFlowCheck DragOrderCheck NotificationPreviewCheck SnoozeLayoutCheck
  python3 checks/run.py --serial "$serial" --landscape --only CardMotionCheck ForegroundAppCheck SnoozeLayoutCheck NotificationPreviewCheck NavigationCheck WallpaperCheck FloatingWallpaperCheck PhotoPickerFlowCheck FolderIconCheck SettingsBackupCheck RecentFlowCheck InlineSnoozeCheck CustomSnoozeCheck DragOrderCheck
done
```

The full suite has ten JVM test programs and 29 instrumentation entries. The runner resets permissions/state per entry and rebinds the listener after instrumentation restarts the process. Checks cover real notification capture/retention/snoozing, capacity overflow, navigation, native drag, accessibility actions, layout, style overrides, real photo-picker cancellation/selection and background persistence across process restart after deleting the original image. The foreground check verifies that the same app remains visible and resumed while navigating the floating card. Checks also cover floating artwork and fallback after replacing a live wallpaper, full-screen default styling, system wallpaper changes and alignment across the card edge, folder icons, settings backup and restore, and actual recent-app launches with Usage Access off and on.

Results are written to ignored `checks/build/results/`; lint reports go to `build/reports/lint/`. Lint treats warnings as errors. The narrow exceptions are documented uses of SDK 36, user-enabled Usage Access, third-party icon resource lookup, and a GestureDetector that already calls `performClick`. The SDK-only photo picker uses the native Activity result callbacks; their deprecation is suppressed locally instead of adding AndroidX solely for that wrapper. Only Android 13 and 14 use the legacy edge-to-edge window setting. Drawable's required deprecated `getOpacity` override is also localized.

Emulator checks do not certify physical-device power policies, the owner's production certificate, real MacroDroid scripts or hardware-button triggers. The AINOTE 2 project is maintained separately.

## Button mappings and navigation

Start the side tab and turn on **Keep current app visible**. Existing MacroDroid **Launch Activity** mappings now open the same floating card as the edge tab, at the selected folder or Notifications. Android can still briefly pause the current app while the activity hands off to the overlay. The activity uses the full-screen layout if the tab is stopped, overlay access is missing, floating mode is off, or the full-screen preview is open.

To avoid launching any activity, use **Send Intent** with target **Broadcast**, package `dev.vlad.socialmenu`, the action below and no class or extras. Keep your existing button trigger. This option only works with the tab running, the phone unlocked and floating mode active. Android requires the sender to hold MacroDroid's own signature permission. If your version doesn't supply that permission, use Launch Activity.

| Card | Launch Activity component | Send Intent action |
| --- | --- | --- |
| Main card | Use the edge tab | `dev.vlad.socialmenu.OPEN_SHORTCUTS` |
| Social | `dev.vlad.socialmenu.MenuActivity` | `dev.vlad.socialmenu.OPEN_SOCIAL` |
| Dev tools | `dev.vlad.socialmenu.DevMenuActivity` | `dev.vlad.socialmenu.OPEN_DEV` |
| Settings | `dev.vlad.socialmenu.SettingsMenuActivity` | `dev.vlad.socialmenu.OPEN_SETTINGS` |
| Notifications | `dev.vlad.socialmenu.NotificationsMenuActivity` | `dev.vlad.socialmenu.OPEN_NOTIFICATIONS` |

The foreground instrumentation check exercises both mappings with a disposable MacroDroid fixture, including repeated button presses, rejection of a sender without the permission, and the full-screen opt-out.

When a mapped shortcut opens a card, a two-part rocker appears at the screen edge. The pressed half lights red. The built-in mappings use Volume Up for Social and Dev tools and Volume Down for Notifications. For a different mapping, send a string extra named `volume_key` with value `up` or `down`. Unassigned shortcuts show a neutral rocker. It follows screen rotation and stays still with animations disabled. Side Tab shows one marker per delivered shortcut action.

On the Galaxy Z Fold8 (SM-F971 family), the initial position and length follow the [folded and unfolded device diagrams in Samsung’s user manual](https://content.etilize.com/User-Manual/1089674910.pdf#page=6). To match your handset by eye, open **Align volume marker** in setup, align the seam and tap **Save position**. The cover and inner screens remember separate positions.

Renaming a group preserves its component and stored membership. MacroDroid owns the hold/double-press trigger; the APK does not intercept hardware keys. Back returns from groups/history/notifications to the main panel, cancels app picking, or steps out of snooze editing. Back on the main panel and outside taps close the panel. Launching an app closes the cards.

See [release notes](CHANGELOG.md) for version history.
