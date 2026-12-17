# Android Side Tab

Side Tab puts your app folders, Favorites, recent apps and notifications on the right edge of your screen. On a Samsung Galaxy Z Fold, you can move the handle down to thumb height on the cover or inner screen. On a large Android phone or tablet, you can open a reading folder or snooze an alert while the page you were reading stays visible.

**Android 13 or newer · Version 2.29-android (37)**

> [!IMPORTANT]
> On **AINOTE 2**, the default **Mail** shortcut opens email account setup. To open your mail, select **Mail** and choose the **Mail details** activity. [See the steps for new and existing shortcuts](#open-mail-on-ainote-2).

| Galaxy Z Fold · dark cards | Tablet · E Ink mode |
| --- | --- |
| <img src="docs/images/fold-shortcuts.png" width="300" alt="Dark phone card with app folders, Favorites, Recent Apps and a notification count on the bell"> | <img src="docs/images/tablet-shortcuts.png" width="300" alt="White tablet card with a handle on its left, reading and file folders, Favorites and recent apps"> |

## First setup on a sideloaded installation

1. Install the standalone **SideTab-tablet.apk** and open **Side Tab** from its app icon. This installer works on phones and tablets. To build it yourself, see [Build](#build).
2. For notification management, open **Permissions → Notification access** and select **Side Tab notifications**. If Android shows a **Restricted setting** message, acknowledge it and return to Side Tab. Tap **Permissions → App settings** to open Android’s **App info** page. You can also reach it from **Android Settings → Apps → Side Tab**.
3. On **App info**, open the **⋮** menu in the upper-right corner and choose **Allow restricted settings**. Confirm if Android asks. Do this only for an APK whose source you trust. If Android already lets you grant notification access, go straight to step 4. Menu wording varies by device. [Android’s restricted settings guide](https://support.google.com/android/answer/12623953?hl=en)
4. Return to **Side Tab → Permissions → Notification access → Side Tab notifications** and enable access. This is the step that lets Side Tab read and manage alerts. For the optional lock-screen handle, use **Permissions → Lock-screen tab → Side Tab on lock screen** and enable that service separately.

| In Side Tab setup | On Android’s App info page |
| --- | --- |
| <img src="docs/images/setup-permissions.png" width="380" alt="The App settings button at the bottom of Permissions"> | <img src="docs/images/allow-restricted-settings.png" width="380" alt="Side Tab App info with the three-dot menu open and an arrow pointing to Allow restricted settings"> |

### Start the tab

| In Side Tab setup | What to do |
| --- | --- |
| **Permissions → Display over other apps** | Allow Side Tab to appear on top, then return and tap **Start side tab**. Drag the handle up or down the right edge and tap it to open the drawer. |
| **Permissions → Recent apps access** | Enable Usage Access to show recently opened apps and clear retained alert counts when you open their apps elsewhere. |
| **Tab behavior → Keep current app visible** | Leave this on for a floating drawer over your current app. Tap the attached handle again to slide it closed. |
| **Permissions → Running indicator** | Allow Side Tab to show its own running notification if you want it. **Notification access**, above, controls alerts from other apps. |

To try the layout before granting overlay access, tap **Open shortcuts** in setup. The app icon always takes you back to setup.

## Navigate on a Fold or tablet

- **Tap Search** (the magnifying glass) beside Alerts or Favorites to see suggested apps. Type part of an app name to search installed apps. Clear the text to see suggestions again.
- **The top-right button** shows **Alerts** with a count on the main card. On Notifications and inside folders, tap **★ Favorites** in the same spot to return to the main card without opening, dismissing or snoozing alerts. This works in every display mode, including E Ink.
- **From the main card**, tap a folder with one app to launch that app directly. Empty folders and folders with multiple apps open normally. Hold and release any folder to open it for editing. Tap a Favorite or recent app to switch to it. Swipe left across the card to see Notifications. Swipe right to close. If you have more folders than fit across the top, swipe the folder strip to browse them.
- **Inside a folder**, tap the single **+ Add app** button after the last shortcut. Hold the active folder tab for Rename folder, Choose folder icon, and Add app. Swipe right to return to the main card. To make a folder like **Read** below, choose **Folders → Add app folder** in setup.
- The main card grows to fit all three Favorites rows and Recent Apps. Short screens use tighter spacing and single-line labels when needed. Very small windows still allow scrolling.
- **Tap Favorites or its pencil** to edit any of the twelve slots. Hold and release an app in Favorites or a folder for **Change icon** or removal. Drag it onto another position to reorder. A missing Favorite stays marked **Unavailable** until reinstalled, replaced or removed.
- **Open a specific screen** in an app by [choosing an activity](#choose-what-a-shortcut-opens) when you add the shortcut.
- **Tap Recent Apps** below Favorites to scroll beyond the four most recent apps. Hold any recent app to open its Android **App info** page and choose **Force stop** there if necessary. This can discard unsaved work.

<img src="docs/images/reading-folder.png" width="320" alt="An E Ink folder named Read with Kindle, Play Books, and Libby (version 2.19)">

## Choose what a shortcut opens

Tap **Add app** in Favorites or a folder, then select the app. If the app exposes other screens, Side Tab shows a searchable list of activities. Tap **Open app** to use the app's usual starting screen, or tap an activity to save a shortcut to that screen. Apps with only one available destination are added directly.

To change an existing shortcut, hold and release its icon, then tap **Change launch target**. You can switch back by choosing **Open app**. Some activities require information from the original app and may close or redirect when opened directly.

### Open Mail on AINOTE 2

On the iFLYTEK AINOTE 2, tapping the default **Mail** icon can take you to email account setup. Use **Mail details** to go straight to your mail.

1. In Favorites or a folder, tap **Add app** and select **Mail**. If you already have a Mail shortcut, hold and release it, then tap **Change launch target**. If Mail is the only shortcut in a folder, hold and release the folder first to see the icon.
2. In **Search activities**, type `mail` and tap **Mail details**. Choosing **Open app** keeps the account setup screen as the destination.
3. If you started from **Side Tab → Folders → + Add apps**, tap **Add (1)** or the count shown to save your selection. Shortcuts added directly on the card save immediately.

## Manage notifications from the edge

With notification access enabled, Side Tab groups ordinary alerts by app. It saves a short preview on the device and clears the captured alert from Android’s notification shade. Calls, alarms and ongoing notifications stay in the shade. Each row shows an app’s count and latest available preview.

<img src="docs/images/notification-card.png" width="350" alt="Notifications card showing one Drive upload alert with a preview and the dismiss and snooze gesture hint">

| On the Notifications card | Result |
| --- | --- |
| Tap an app’s row | Use the original alert’s activity action to open the displayed item. Open the app if the action is missing or expired. |
| Swipe the row left | Dismiss that app’s waiting alerts. |
| Swipe the row right | Snooze that app’s waiting alerts for one hour. |
| Hold the row | Roll days, hours and minutes, use a preset or choose **Custom time**. **Turn off notifications** opens Android’s controls for that app. |
| Swipe right across the header | Close the card without acting on a row. |

By default, tapping the edge handle takes you straight to Notifications when alerts are waiting. Turn off **Tab behavior → Open Notifications when alerts are waiting** if you prefer to open your shortcuts first. You can still tap Alerts or swipe left to reach notifications. **Stop side tab** pauses capture and dismissal. Restarting resumes capture, including eligible alerts still in the shade. When access disconnects, previews and badges disappear. Previously captured history stays private on the device. Tap actions are kept only in memory and can expire after a restart. The sending app determines which item opens.

## E Ink mode

Open **Side Tab → Appearance → E Ink mode**. The white paper background, dark text, black borders and monochrome icons follow the recommended palette from the [AINOTE 2 Side Tab project](https://github.com/vlad8110/ainote2-side-tab). The palette applies to setup, the handle and the cards. It works on a Fold’s color display as well as on tablets. Turn it off to return to your previous background choice.

| Standard | E Ink |
| --- | --- |
| <img src="docs/images/setup-appearance.png" width="295" alt="Appearance with icon size and label switches above wallpaper options"> | <img src="docs/images/setup-ink.png" width="295" alt="Appearance settings with E Ink mode on"> |

## Search and suggestions

Open Search for up to twelve suggestions in three rows of four. With **Permissions → Recent apps access**, Side Tab looks at the past seven days of app usage. Apps you often use around this time on similar days rank higher. Favorites fill empty slots. Without enough history or Favorites, Search shows a browsable list. Apps excluded from Recent Apps stay out of suggestions, but you can find them by typing.

Open **Side Tab → Suggestions** and check the apps to exclude. You can type a name to find it. Uncheck an app to bring it back. Changes take effect immediately and are saved with settings backups. Exclusions also apply to the Favorites and all-apps fallback in Search. They leave your actual Favorites, folders, Recent Apps and typed search results alone.

<img src="docs/images/suggestion-settings.png" width="290" alt="Suggestions settings with a filter and checkboxes for excluded apps">

**Permissions → Location for suggestions** is off by default. If enabled, Search asks Android for an approximate area when it opens. Over time, apps you launch from Search in the same area move up. No background or precise location permission is needed. Search works if Android has no recent fix or your tablet has no location hardware.

## Privacy

**The developer collects no data.** Side Tab runs on your device, has no Internet permission and sends no analytics. Notification access lets it read alert titles and previews. It keeps bounded previews in private app storage so you can read, dismiss or snooze them. The app requests no storage or media library permissions. **Back up settings** writes only when you choose a destination. The exported file includes settings and app choices and excludes notification history, recent activity and photos.

Search processes usage events locally. With location suggestions enabled, Side Tab stores daily app launch counts under device-specific area identifiers, without saving coordinates. It drops counts older than the last 30 days when it next ranks by area. Turning the option off clears all area counts. They are excluded from settings backups.

## Wallpaper and display options

**Keep current app visible** is on by default. Tap the right-edge handle to slide the shortcut drawer over the current app. The handle moves with the drawer at your chosen height. Tap it again to slide the drawer back into the edge. Folder navigation, pickers and Notifications use the same overlay window. Back or a tap outside the main card closes it. The underlying activity can remain resumed. Apps that restrict overlays or pause when they lose input focus may behave differently. Selecting an app shortcut deliberately switches apps.

Turn **Keep current app visible** off for the full-screen backdrop. **Open shortcuts** in setup always previews this layout. The card stays clear of system bars and the display cutout. This mode covers the current app and can pause it. The running-tab notification opens the floating card.

Open **Side Tab → Appearance** to turn on **Larger icons** or **Hide icon labels** independently. Both options apply to the top tabs, Favorites, folders, Recent Apps and Search in standard and E Ink modes. Screen readers still announce each shortcut. The app picker and notifications keep their text.

The default background is **AMOLED Black**. Tap **Choose wallpaper** and select an image in Android’s photo picker. One image applies to all cards, both floating and full-screen. It is centered and cropped to fill each card without stretching. The phone’s home and lock screen wallpapers are unchanged. Old matching settings fall back to black.

- Select **AMOLED Black** to hide the photo, then **Saved wallpaper** to show it again.
- Tap **Choose wallpaper** to replace the photo. Cancelling or choosing an unreadable image keeps your previous selection.
- Tap **Remove wallpaper** to delete the private copy and return to black. Your original image stays in your library.
- **Monochrome** controls color independently. E Ink mode keeps its white paper style.

Side Tab stores one scaled copy in private, non-backed-up storage, up to 1536 pixels on the long edge. It retains no photo URI and requests no storage permission. Pick a photo again when setting up another device.

The optional Accessibility service supplies the lock-screen handle. It cannot read screen content, take screenshots or perform gestures. It requests Android’s key filter only if you enable **Hold Volume Down for Search**. The filter ignores other keys, returns all events to Android and stores no keystrokes. Opening a card from the lock screen requires your normal device unlock.

Notification titles and bounded previews stay in private app preferences until the app opens or the user dismisses them. New retained captures are limited to 256 entries. At capacity, additional alerts remain in Android's notification drawer and still contribute to counts; opening apps frees capacity. Previously saved history is preserved. Saves precede Android dismissal, and idle usage polls no longer repeatedly serialize an unchanged ledger.

Snooze supports one hour by swipe, or 30 minutes, two hours, tomorrow at 9 AM and a custom local date/time. Preset options scroll on short screens with Back kept visible; unfinished custom snoozes survive recreation. Android can defer wakeups during deep idle.

Photos/Screenshots automation entries require local scripts and MacroDroid configuration.

## Folders and Recent Apps

Open **Side Tab → Folders**. Tap **Add app folder**, enter a name and tap **Create**. The new folder appears first on the card.

- Drag the six dots beside a folder to move it. Hold near the top or bottom to scroll. You can also tap the dots and choose **Move up** or **Move down**. Settings and the main card share the same order.
- Tap **Rename** under a folder, enter its new name and tap **Save**. Its apps and position stay the same.
- Tap the folder icon or **Change icon** to choose a symbol, an installed app icon or an icon from a compatible pack. **Automatic (first app)** follows the first available app.
- The count under each folder name shows how many apps are available on this device. Tap **+ Add apps**, select each app and [choose what it opens](#choose-what-a-shortcut-opens) if prompted. Tap **Add** with the selection count to save. Selections stay checked as you search. Tap a selected app again to deselect it. Back exits the picker without adding apps.
- To delete a custom folder, tap **Remove** beside its name and confirm. Only the folder and its shortcuts are deleted. Installed apps and Favorites stay in place.
- Removing a built-in folder hides it from the tab. Its apps, icon and hardware shortcuts are preserved. Tap **Restore** under **Removed from tab** to bring it back.

| Setup | Folders | Folders in E Ink mode |
| --- | --- | --- |
| <img src="docs/images/setup-home.png" width="245" alt="Side Tab home with Folders first"> | <img src="docs/images/setup-folders.png" width="245" alt="Drag handles, app counts and folder controls on Android"> | <img src="docs/images/setup-folders-ink.png" width="245" alt="The same folder controls in E Ink mode"> |

You can also hold an active folder tab on the card and tap **Choose folder icon**. Tap **Icon packs** in either standard or E Ink mode, choose a pack by name, then search or scroll and tap an icon. Tap the pack name to switch packs or **All icons** to see symbols and apps again. The same picker works for shortcut icons in folders and Favorites. Packs must be installed on the device. Side Tab reads compatible launcher packs and Lawnicons with individual drawable resources listed in `drawable.xml` or `appfilter.xml` under resources or assets. Themes that only restyle existing icons may have no individual icons to pick. A custom app icon applies to that app across folders and Favorites. The selected icon also appears on the main panel. **Automatic (first app)** returns to the first available app or a plain folder when empty. If an icon app is disabled or removed, the folder uses Automatic until it becomes available again. Hold the active tab and choose **Rename folder**. Icon choices are independent of membership, badges, folder order and hardware mappings.

Enable **Permissions → Recent apps access** in setup. The panel shows up to four distinct launchable apps from the last seven days, newest first. Tap **Recent Apps** to scroll through every available entry in that period. This is usage history, so an app may have already stopped. Both views refresh when opened. Side Tab, the home launcher, System UI, Bumble, Tinder, Plenty of Fish and BLK are excluded. Revoking Usage Access hides history when the panel resumes.

## Settings backup

Choose **Backup & restore → Back up settings** to save a JSON file through Android Files. It includes folders and their order, hidden built-in folders, shortcuts and their chosen activities, icon overrides, twelve Favorites, suggestion exclusions, appearance switches and handle position. The file is unencrypted and can reveal which apps you use. Store it privately. This release writes backup format 11 and reads formats 1 through 11. Backups from before the floating drawer default to keeping the current app visible.

Choose **Backup & restore → Restore settings**, select a trusted backup and confirm replacement. Side Tab validates the format, version and values before offering to restore. Apps missing on the new device stay in the saved choices until installed. Background photos, notification data, recent history, permissions, service activation and automation scripts are excluded. Grant permissions separately on a new device.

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
  python3 checks/run.py --serial "$serial" --portrait --only ActivityShortcutCheck SearchCheck CompactLayoutCheck CardMotionCheck SettingsBackupCheck ForegroundAppCheck WallpaperCheck FloatingWallpaperCheck NavigationCheck PhotoPickerFlowCheck DragOrderCheck NotificationPreviewCheck SnoozeLayoutCheck
  python3 checks/run.py --serial "$serial" --landscape --only ActivityShortcutCheck SearchCheck CompactLayoutCheck CardMotionCheck ForegroundAppCheck SnoozeLayoutCheck NotificationPreviewCheck NavigationCheck WallpaperCheck FloatingWallpaperCheck PhotoPickerFlowCheck FolderIconCheck SettingsBackupCheck RecentFlowCheck InlineSnoozeCheck CustomSnoozeCheck DragOrderCheck
done
```

The full suite has twelve JVM test programs and 36 instrumentation entries. The activity shortcut check opens a public screen in a test app, switches back to normal launch and verifies that private, disabled and permission-protected screens are unavailable. The runner resets permissions/state per entry and rebinds the listener after instrumentation restarts the process. Checks cover suggestion ranking, optional location, app search, real notification capture/retention/snoozing, capacity overflow, navigation, native drag, accessibility actions, layout, style overrides, background selection across process restart, deep links, listener lifecycle and icon pack selection. The foreground check verifies that the same app remains visible and resumed while navigating the floating card. Checks also cover the Android photo picker, private storage, cancellation, removal, replacement and display in floating and full-screen cards, folder icons, settings backup and restore, and actual recent-app launches with Usage Access off and on.

Results are written to ignored `checks/build/results/`; lint reports go to `build/reports/lint/`. Lint treats warnings as errors. The narrow exceptions are documented uses of SDK 36, user-enabled Usage Access, third-party icon resource lookup, and a GestureDetector that already calls `performClick`. The SDK-only photo picker uses the native Activity result callbacks; their deprecation is suppressed locally instead of adding AndroidX solely for that wrapper. Only Android 13 and 14 use the legacy edge-to-edge window setting. Drawable's required deprecated `getOpacity` override is also localized.

Emulator checks do not certify physical-device power policies, the owner's production certificate, real MacroDroid scripts or hardware-button triggers. The AINOTE 2 project is maintained separately.

## Button mappings and navigation

To open Search **while Volume Down is still held**, start the tab, keep **Tab behavior → Keep current app visible** on, and enable **Permissions → Lock-screen tab** in Android Accessibility. Turn on **Tab behavior → Hold Volume Down for Search**. This device-only switch starts off and stays out of settings backups. On an awake, unlocked phone the detector opens Search after 350 ms. A short tap still adjusts volume according to your phone or macro settings. A hold can also change the volume if no other tool handles it.

Side Tab keeps the current Search card and typed text if another Search request arrives. After a successful hold, Side Tab ignores duplicate automation requests for Search for two seconds after release, even if you’ve left the card. A new physical Volume Down press resets that timer. You can keep your MacroDroid volume retention and screenshot actions. Turn the switch off to go back to MacroDroid timing.

To open Search on **Volume Down long press** using MacroDroid alone, edit the existing hold macro in MacroDroid. Replace its launch action with **Launch Activity → Side Tab → Side Tab – Search**. Keep the same trigger and constraints. Leave single and double presses unchanged. For a separate main card gesture choose **Side Tab – Main card**. The main card always opens shortcuts, even when an edge tap would open waiting notifications.

Start the side tab and turn on **Keep current app visible**. Existing MacroDroid **Launch Activity** mappings now open the same floating card as the edge tab, at the selected folder or Notifications. Android can briefly pause the current app while the activity hands off to the overlay. Tapping Search with location suggestions enabled also uses this handoff for while-in-use access. The activity uses the full-screen layout if the tab is stopped, overlay access is missing, floating mode is off, or the full-screen preview is open.

To avoid launching any activity, use **Send Intent** with target **Broadcast**, package `dev.vlad.socialmenu`, the action below and no class or extras. Keep your existing button trigger. This option only works with the tab running, the phone unlocked and floating mode active. Android requires the sender to hold MacroDroid's own signature permission. If your version doesn't supply that permission, use Launch Activity.

| Card | Launch Activity component | Send Intent action |
| --- | --- | --- |
| Search | `dev.vlad.socialmenu.SearchMenuActivity` | `dev.vlad.socialmenu.OPEN_SEARCH` |
| Main card | `dev.vlad.socialmenu.ShortcutMenuActivity` | `dev.vlad.socialmenu.OPEN_SHORTCUTS` |
| Social | `dev.vlad.socialmenu.MenuActivity` | `dev.vlad.socialmenu.OPEN_SOCIAL` |
| Dev tools | `dev.vlad.socialmenu.DevMenuActivity` | `dev.vlad.socialmenu.OPEN_DEV` |
| Settings | `dev.vlad.socialmenu.SettingsMenuActivity` | `dev.vlad.socialmenu.OPEN_SETTINGS` |
| Notifications | `dev.vlad.socialmenu.NotificationsMenuActivity` | `dev.vlad.socialmenu.OPEN_NOTIFICATIONS` |

For location suggestions, prefer Launch Activity. A broadcast alone may lack foreground location access.

The foreground instrumentation check exercises both mappings with a disposable MacroDroid fixture, including repeated button presses, rejection of a sender without the permission, and the full-screen opt-out.

When a mapped shortcut opens a card, a two-part rocker appears at the screen edge. The pressed half lights red. The built-in mappings use Volume Up for Social and Dev tools and Volume Down for Search, the main card and Notifications. For a different mapping, send a string extra named `volume_key` with value `up` or `down`. Unassigned shortcuts show a neutral rocker. It follows screen rotation and stays still with animations disabled. Side Tab shows one marker per delivered shortcut action.

On the Galaxy Z Fold8 (SM-F971 family), the initial position and length follow the [folded and unfolded device diagrams in Samsung’s user manual](https://content.etilize.com/User-Manual/1089674910.pdf#page=6). To match your handset by eye, open **Tab behavior → Align volume marker**, align the seam and tap **Save position**. The cover and inner screens remember separate positions.

Renaming a group preserves its component and stored membership. MacroDroid continues to handle other button gestures. Back returns from groups/history/notifications to the main panel, cancels app picking, or steps out of snooze editing. Back on the main panel and outside taps close the panel. Launching an app closes the cards.

See [release notes](CHANGELOG.md) for version history.
