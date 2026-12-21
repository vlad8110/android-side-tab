# Android Side Tab

[**Download SideTab-tablet.apk**](https://github.com/vlad8110/android-side-tab/releases/latest/download/SideTab-tablet.apk) · [Latest release](https://github.com/vlad8110/android-side-tab/releases/latest) · Android 13 or newer

Side Tab puts shortcuts, folders, recent apps and notifications within thumb reach on a large phone, foldable or tablet. Tap the right edge to open a floating card over the app you’re using. Tap the handle again to put it away.

**New in 2.66** · Open **Side Tab → Read me** for the offline guide. It’s also available below the two starting layouts, before you grant any permissions. Tap a topic to expand it.

[Install or update](#install-or-update) · [Permissions](#permissions-and-restricted-settings) · [Gestures](#navigate-on-a-fold-or-tablet) · [AINOTE 2 Mail](#open-mail-on-ainote-2) · [Notification colors](#notification-colors) · [Backup](#settings-backup) · [Privacy](#privacy)

| Regular mode · Productivity folder | E Ink · Favorites |
| --- | --- |
| <img src="docs/images/guide/regular-folder.png" width="288" alt="Productivity folder with Gmail, Calendar, Drive and Add app"> | <img src="docs/images/guide/ink-favorites.png" width="288" alt="White E Ink card with Home, Back and Recent Apps in the first row"> |

## Install or update

Download **SideTab-tablet.apk** from the release assets and open it on your device. If prompted, allow the browser or file manager you used to install the APK. You can turn that permission off again afterward.

| What’s installed now? | What to do |
| --- | --- |
| **Side Tab for Android** from this project, including 2.44 or 2.65 | Choose **Update** to keep folders, Favorites, colors and settings. If the installer rejects the update, keep the existing installation and [back up your settings](#settings-backup) before troubleshooting. A locally built APK may use a different signing key. |
| **[Side Tab AINOTE 2](https://github.com/vlad8110/ainote2-side-tab)** | Open the original app and tap **Stop side tab**. Install **Side Tab** alongside it, choose **E Ink · AINOTE 2** and follow the setup steps below. The two apps have separate settings and permissions. To go back, stop the new tab and start the original. |
| **First installation** | Choose **Install**, open **Side Tab** from its app icon and pick a starting layout. |

### Start the tab

1. Choose **Standard Android** for dark cards with Social, Productivity and Tools, or **E Ink · AINOTE 2** for white cards with Notes, Reading and Work. Side Tab uses apps already installed on your device. Updating an existing Android installation skips this choice.
2. Tap **Open shortcuts** for a full-screen preview, or go straight to **Permissions → Display over other apps** and allow Side Tab to appear on top.
3. Return to Side Tab and tap **Start side tab**. Open the app icon whenever you want to return to settings.
4. Set the handle height under **Tab behavior → Tab position**. Leave **Keep current app visible** on for the floating drawer.

**On AINOTE 2**, some firmware also has overlay controls for individual apps. If the tab disappears in one app, check that app’s setting on the tablet. The built-in Files app may block overlays. If Mail opens account setup, [choose Mail details](#open-mail-on-ainote-2).

| First launch | Settings | Offline guide |
| --- | --- | --- |
| <img src="docs/images/guide/choose-layout.png" width="245" alt="Choose Standard Android, E Ink or Read me before setup"> | <img src="docs/images/guide/setup-home.png" width="245" alt="Settings with Permissions and Read me below Tab behavior"> | <img src="docs/images/guide/read-me.png" width="245" alt="Read me with the three steps to start the edge tab expanded"> |

## Permissions and restricted settings

**Display over other apps** is the only permission needed for the basic floating drawer. Pick the other features you want under **Side Tab → Permissions**.

| Setting | When to enable it |
| --- | --- |
| **Notification access** | To manage other apps’ alerts. Select **Side Tab notifications**. Side Tab saves previews locally and removes captured alerts from the Android shade. |
| **Recent apps access** | To show usage history, improve suggestions and clear retained alerts when you open their app elsewhere. |
| **Lock-screen tab** | To use Android Back, the system task switcher, the optional lock-screen handle or Volume Down search. Enable **Side Tab on lock screen** in Accessibility. Home works without it. |
| **Location for suggestions** | To rank suggestions by approximate area. This starts off. |
| **Running indicator** | To show Side Tab’s own running notification. This permission does not give access to other apps’ alerts. |

### If Android says “Restricted setting”

1. Try enabling the desired notification or accessibility service first. If Android blocks it, dismiss the warning.
2. Open **Side Tab → Permissions → App settings** or **Android Settings → Apps → Side Tab**.
3. Open **⋮ → Allow restricted settings** and confirm if asked. Only do this for a build you trust. Menu names vary by device. If Android already lets you enable the service, skip this step.
4. Return to **Side Tab → Permissions** and enable the service you originally selected. Allowing restricted settings alone doesn’t turn it on.

See [Android’s guide to restricted settings](https://support.google.com/android/answer/12623953?hl=en).

| In Side Tab setup | On Android’s App info page |
| --- | --- |
| <img src="docs/images/setup-permissions.png" width="330" alt="App settings at the bottom of Permissions"> | <img src="docs/images/allow-restricted-settings.png" width="330" alt="App info with Allow restricted settings in the overflow menu"> |

## Navigate on a Fold or tablet

| Gesture | Result |
| --- | --- |
| **Tap the edge handle** | Open Favorites, or Notifications when alerts are waiting. To always start with Favorites, turn off **Tab behavior → Open Notifications when alerts are waiting**. |
| **Hold the handle** | In regular mode on an unlocked device, see up to three folders in saved order. Tap one, or slide onto it and release. A light tick follows your selection when system touch feedback is on. Tap outside or press Back to cancel. |
| **Swipe left across the dots** | Cycle through Favorites, Notifications if available, then each visible folder in order and back to Favorites. The long mark shows your current page. |
| **Swipe right across the dots** | Reverse the order. From Favorites, start at the rightmost folder. |
| **Swipe down** | Open Search with the input focused. In a scrolled list, swipe down on the tabs or scroll to the top first. From Search results, swipe left for Favorites or right to go back. |
| **Swipe up from the bottom third of Favorites** | Open Side Tab’s [recent app history](#recent-app-actions). With TalkBack, use **Open recent apps** on the star or bell. Swipe right or tap the star to return. |
| **Swipe up inside a folder** | Scroll through the folder. Swipe the tab strip horizontally to browse additional folders. |
| **Tap the attached handle** | Close the floating card. Back or a tap outside the main card also closes it. |

On Favorites, **hold the star or bell** to edit up to 12 shortcuts. Drag a shortcut to reorder it. Hold and release to change its icon or remove it. A missing Favorite stays marked **Unavailable** until reinstalled, replaced or removed.

A tap on a folder with one app launches that app directly. Hold and release the folder or swipe to its page to open the folder itself. Tap **+ Add app** after the last shortcut. Hold the selected folder tab for **Rename folder**, **Choose folder icon** and **Add app**.

In **Appearance**, use **Move tabs to bottom** to move the whole row. The regular bar uses rounded buttons with a muted red selection and a tint from the phone’s wallpaper colors. E Ink keeps a compact black and white layout. The handle stays fixed until you adjust **Tab position** in settings.

## Choose what a shortcut opens

Tap **Add app** in Favorites or a folder, then select the app. If the app exposes other screens, Side Tab shows a searchable list of activities. Tap **Open app** to use the app's usual starting screen, or tap an activity to save a shortcut to that screen. Apps with only one available destination are added directly.

To change an existing shortcut, hold and release its icon, then tap **Change launch target**. You can switch back by choosing **Open app**. Some activities require information from the original app and may close or redirect when opened directly.

### Open Mail on AINOTE 2

The E Ink starter looks for an accessible **Mail details** activity for both Work and Favorites. On the iFLYTEK AINOTE 2, the ordinary Mail launcher can take you to account setup. If an existing shortcut opens setup or the starter did not find the inbox, follow these steps.

1. In Favorites or a folder, tap **Add app** and select **Mail**. If you already have a Mail shortcut, hold and release it, then tap **Change launch target**. If Mail is the only shortcut in a folder, hold and release the folder first to see the icon.
2. In **Search activities**, type `mail` and tap **Mail details**. Choosing **Open app** keeps the account setup screen as the destination.
3. If you started from **Side Tab → Folders → + Add apps**, tap **Add (1)** or the count shown to save your selection. Shortcuts added directly on the card save immediately.

<img src="docs/images/guide/mail-open.png" width="315" alt="E Ink Read me with the migration steps and Mail details instructions expanded">

## Manage notifications from the edge

With notification access enabled, Side Tab groups ordinary alerts by app. It saves a short preview on the device and clears the captured alert from Android’s notification shade. Calls, alarms and ongoing notifications stay in the shade. Each row shows an app’s count and latest available preview.

<img src="docs/images/notification-card.png" width="350" alt="Notifications card showing one Drive upload alert with a preview and the dismiss and snooze gesture hint">

| On the Notifications card | Result |
| --- | --- |
| Tap an app’s row | Use the original alert’s activity action to open the displayed item. Open the app if the action is missing or expired. |
| Swipe the row left | Dismiss that app’s waiting alerts. |
| Swipe the row right | Snooze that app’s waiting alerts for one hour. |
| Hold the row | Roll days, hours and minutes, use a preset or choose **Custom time**. **Turn off notifications** opens Android’s controls for that app. |
| Swipe right across the dots | Go to Favorites without acting on a row. |

When the last alert is dismissed, snoozed or cleared, the bell, Notifications page and its dot disappear. If you were viewing Notifications, Side Tab returns to Favorites. An open folder stays in place. The Notifications shortcut opens Favorites while the inbox is empty.

| No alerts | One alert waiting |
| --- | --- |
| <img src="docs/images/guide/ink-favorites.png" width="285" alt="Selected Favorites star and four page markers for Favorites and three folders"> | <img src="docs/images/guide/ink-alerts.png" width="285" alt="Alerts bell with a count of one and a fifth page marker"> |

By default, tapping the edge handle takes you straight to Notifications when alerts are waiting. Turn off **Tab behavior → Open Notifications when alerts are waiting** if you prefer to open your shortcuts first. When alerts are waiting, you can still tap the bell or swipe left from Favorites. **Stop side tab** pauses capture and dismissal. Restarting resumes capture, including eligible alerts still in the shade. When access disconnects, previews and badges disappear. Previously captured history stays private on the device. Tap actions are kept only in memory and can expire after a restart. The sending app determines which item opens.

### Notification colors

In regular color mode, the edge tab and the Alerts bell show the highest-priority waiting notification. A new alert gives the visible tab one gentle pulse when Android animations are enabled. Gray means no alerts. E Ink and monochrome keep their existing black and white indicators.

Open **Side Tab → Notification colors**, search for an app and tap its name. Choose a color to assign all its alerts the same priority, or select **Automatic** to use the type Android reports. Changes apply to waiting alerts immediately. The order below runs from highest to lowest.

| Color | Automatic assignment |
| --- | --- |
| Red | Missed calls, errors and other high-importance alerts without a more specific type |
| Amber | Calendar events and reminders |
| Blue | Email, messages and recognized conversations, including social DMs |
| Purple | Social activity and other posts from recognized social apps |
| Sage | Other notifications |

Some apps leave out the type. Side Tab uses Android’s notification metadata and the app identity to choose a color. It does not read message text to decide. Older saved alerts without a type use the app fallback. Snoozed alerts leave the priority order until they return.

<img src="docs/images/guide/color-picker.png" width="315" alt="Calendar color picker with Automatic, Red, Amber, Blue, Purple and Sage in priority order">

## E Ink mode

Open **Side Tab → Appearance → E Ink mode**. Switching the display keeps your folders, Favorites and icons. On a fresh installation, the E Ink starter adds Home, Back, Recent Apps and Settings to the first row and looks for installed note, calendar, email, recorder, file, browser, calculator and translation apps for the other rows. Tap **Add app** to fill empty slots. The white paper background, dark text, black borders and monochrome icons follow the recommended palette from the [AINOTE 2 Side Tab project](https://github.com/vlad8110/ainote2-side-tab). The palette applies to setup, the handle and the cards. It works on a Fold’s color display as well as on tablets. Turn it off to return to your previous background choice.

| Standard | E Ink |
| --- | --- |
| <img src="docs/images/setup-appearance.png" width="295" alt="Appearance with icon size and label switches above wallpaper options"> | <img src="docs/images/setup-ink.png" width="295" alt="Appearance settings with E Ink mode on"> |

## Search and suggestions

**Swipe left across suggestions or search results** to go straight to Favorites, even when alerts are waiting. Drags inside the search field still edit text.

**Appearance → Show Search icon** is on by default. Turn it off to hide the magnifying glass. Swiping down and the optional Volume Down shortcut still open Search in both standard and E Ink modes.

Side Tab prepares the app list, suggestions and likely icons in memory when the tab starts. Once ready, Search opens with results already on the card, including when you hold Volume Down. A first launch after Android restarts Side Tab can take a moment. App installs and removals trigger a new list. Background updates to usage rankings take effect the next time you open Search.

Open Search for up to twelve suggestions in three rows of four. With **Permissions → Recent apps access**, Side Tab looks at the past seven days of app usage. Apps you often use around this time on similar days rank higher. Favorites fill empty slots. Without enough history or Favorites, Search shows a browsable list. Apps excluded from Recent Apps stay out of suggestions, but you can find them by typing.

Open **Side Tab → Suggestions** and check the apps to exclude. You can type a name to find it. Uncheck an app to bring it back. Changes take effect immediately and are saved with settings backups. Exclusions also apply to the Favorites and all-apps fallback in Search. They leave your actual Favorites, folders, Recent Apps and typed search results alone.

<img src="docs/images/suggestion-settings.png" width="290" alt="Suggestions settings with a filter and checkboxes for excluded apps">

**Permissions → Location for suggestions** is off by default. If enabled, Search asks Android for an approximate area when it opens. Over time, apps you launch from Search in the same area move up. No background or precise location permission is needed. Search works if Android has no recent fix or your tablet has no location hardware.

## Privacy

**Side Tab sends no data to the developer.** Side Tab runs on your device, has no Internet permission and sends no analytics. Notification access lets it read alert titles and previews. It keeps bounded previews in private app storage so you can read, dismiss or snooze them. The app requests no storage or media library permissions. **Back up settings** writes only when you choose a destination. The exported file includes settings and app choices and excludes notification history, recent activity and photos.

Search processes usage events locally. With location suggestions enabled, Side Tab stores daily app launch counts under device-specific area identifiers, without saving coordinates. It drops counts older than the last 30 days when it next ranks by area. Turning the option off clears all area counts. They are excluded from settings backups.

## Wallpaper and display options

**Keep current app visible** is on by default. Tap the right-edge handle to slide the shortcut drawer over the current app. The handle moves with the drawer at your chosen height. Tap it again to slide the drawer back into the edge. Folder navigation, pickers and Notifications use the same overlay window. Back or a tap outside the main card closes it. The underlying activity can remain resumed. Apps that restrict overlays or pause when they lose input focus may behave differently. Selecting an app shortcut deliberately switches apps.

Turn **Keep current app visible** off for the full-screen backdrop. **Open shortcuts** in setup always previews this layout. The card stays clear of system bars and the display cutout. This mode covers the current app and can pause it. The running-tab notification opens the floating card.

Open **Side Tab → Appearance** to turn on **Larger icons** or **Hide icon labels** independently. Both options apply to the tab row, Favorites, folders, Recent Apps and Search in standard and E Ink modes. Screen readers still announce each shortcut. The app picker and notifications keep their text.

On high-refresh displays, Side Tab briefly requests the fastest rate available at the current resolution when you open, touch, scroll or close a card. Recent Apps prepares icons ahead of scrolling and keeps the request active as the list coasts. The request ends when the card settles. Android chooses the actual rate. E Ink mode and disabled system animations skip this request.

The default background is **AMOLED Black**. Tap **Choose wallpaper** and select an image in Android’s photo picker. One image applies to all cards, both floating and full-screen. It is centered and cropped to fill each card without stretching. The phone’s home and lock screen wallpapers are unchanged. Old matching settings fall back to black.

- Select **AMOLED Black** to hide the photo, then **Saved wallpaper** to show it again.
- Tap **Choose wallpaper** to replace the photo. Cancelling or choosing an unreadable image keeps your previous selection.
- Tap **Remove wallpaper** to delete the private copy and return to black. Your original image stays in your library.
- **Monochrome** controls color independently. E Ink mode keeps its white paper style.

Side Tab stores one scaled copy in private, non-backed-up storage, up to 1536 pixels on the long edge. It retains no photo URI and requests no storage permission. Pick a photo again when setting up another device.

The optional Accessibility service supplies the lock-screen handle. It cannot read screen content, take screenshots or perform gestures. It requests Android’s key filter only if you enable **Hold Volume Down for Search**. The filter ignores other keys, returns all events to Android and stores no keystrokes. Opening a card from the lock screen requires your normal device unlock.

Notification titles and bounded previews stay in private app preferences until the app opens or the user dismisses them. New retained captures are limited to 256 entries. At capacity, additional alerts remain in Android's notification drawer and still contribute to counts. Opening apps frees capacity. Previously saved history is preserved. Saves precede Android dismissal, and idle usage polls no longer repeatedly serialize an unchanged ledger.

Snooze supports one hour by swipe, or 30 minutes, two hours, tomorrow at 9 AM and a custom local date/time. Preset options scroll on short screens with Back kept visible. Unfinished custom snoozes survive recreation. Android can defer wakeups during deep idle.

Photos/Screenshots automation entries require local scripts and MacroDroid configuration.

## Android navigation shortcuts

Tap **Add app** in Favorites or a folder, or use **Folders → Add apps** in setup. The first choices are **Back**, **Home** and **Recent Apps**, marked **Android**. You can also search for “navigation”.

- **Back** closes the drawer and sends Android Back to the app underneath.
- **Home** goes to your launcher.
- **Recent Apps** opens the Android task switcher. Swipe up from the bottom of Favorites for Side Tab’s own app history.

For Back and Recent Apps, enable **Permissions → Lock-screen tab → Side Tab on lock screen** in Android Accessibility. This also enables the lock-screen handle. Home works without that service.

Hold a shortcut and release it in place, then choose **Change icon**. Pick a built-in symbol, installed app icon or icon pack. The same action shares its icon across Favorites and folders. Choose **Automatic (original icon)** to reset it.

## Follow Smart Launcher icons

When Smart Launcher 6 is your default Home app, Side Tab follows its **Home screen** icon pack. If you use separate Home and app drawer packs, the Home choice wins. Change the pack in Smart Launcher and open Side Tab. The icons update in place when the launcher sends a change notification. Side Tab also checks again on opening so you do not need to restart it.

Favorites, folders, Search, Recent Apps and notifications use the shared artwork. Manually selected symbols and individual pack icons stay in place. Choose **Change icon → Automatic (original icon)** to return a shortcut to the current theme. E Ink and Monochrome still apply their display filters.

Side Tab reads the Home selection and installed icon mappings locally. It never changes your launcher settings. Packs need app mappings in `appfilter.xml` in resources or assets. Apps without a matching icon use their Android artwork. Launcher-only masks, generated effects and per-icon edits may look different.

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
| <img src="docs/images/guide/setup-home.png" width="245" alt="Side Tab home with Folders first"> | <img src="docs/images/setup-folders.png" width="245" alt="Drag handles, app counts and folder controls on Android"> | <img src="docs/images/setup-folders-ink.png" width="245" alt="The same folder controls in E Ink mode"> |

You can also hold an active folder tab on the card and tap **Choose folder icon**. Tap **Icon packs** in either standard or E Ink mode, choose a pack by name, then search or scroll and tap an icon. Tap the pack name to switch packs or **All icons** to see symbols and apps again. The same picker works for shortcut icons in folders and Favorites. Packs must be installed on the device. Side Tab reads compatible launcher packs and Lawnicons with individual drawable resources listed in `drawable.xml` or `appfilter.xml` under resources or assets. Themes that only restyle existing icons may have no individual icons to pick. A custom app icon applies to that app across folders and Favorites. The selected icon also appears on the main panel. **Automatic (first app)** returns to the first available app or a plain folder when empty. If an icon app is disabled or removed, the folder uses Automatic until it becomes available again. Hold the active tab and choose **Rename folder**. Icon choices are independent of membership, badges, folder order and hardware mappings.

Enable **Permissions → Recent apps access** in setup. Swipe up from the bottom third of the Favorites card to see launchable apps from the last seven days, newest first. Each app appears once. This is usage history, so an app may have already stopped. Side Tab prepares Recent Apps while Favorites is open. Once your upward swipe crosses the threshold, the card switches without waiting for you to lift your finger. Recent Apps refreshes in place and loads more rows as you scroll. The list excludes Side Tab, the launcher, System UI and several dating apps. Revoking Usage Access hides history when the panel resumes.

### Recent app actions

Hold an app in **Recent Apps**. Choose one of the following actions.

- **Remove from Recents** hides the entry from Side Tab until you open the app again. The app keeps running. Your Android Recents, Favorites, folders and Search stay unchanged. Side Tab stores the package name and removal time locally and clears the record on refresh after reopening or after seven days. These records stay out of settings backups.
- **Force stop…** sends a stop request and removes the entry from Side Tab when the command succeeds. Side Tab checks Android’s stopped status separately and tells you if it cannot verify the stop. A failed request leaves the entry in place. Unsaved work can be lost and notifications may stop until you reopen the app. Check the name and package in the confirmation dialog, then tap **Force stop** or **Cancel**.
- **Open App info** opens Android’s controls for that app. Use this if you prefer to manage it without Shizuku.

Direct force stop is optional and limited to the primary profile. [Install Shizuku](https://shizuku.rikka.app/download/) version 13 or later, then [start its service](https://shizuku.rikka.app/guide/setup/). On the first attempt, tap **Continue** and allow Side Tab in the Shizuku prompt. This grants elevated access. Only grant it if you trust the build. Each stop still needs confirmation. You can revoke access under **Authorized applications** in Shizuku. If you started Shizuku using wireless debugging or a computer, restart the service after each phone reboot. No helper is needed to remove an entry.

## Settings backup

Choose **Backup & restore → Back up settings** to save a JSON file through Android Files. It includes folders and their order, hidden built-in folders, shortcuts and their chosen activities, icon overrides, twelve Favorites, suggestion exclusions, per-app notification colors, appearance switches and handle position. The file is unencrypted and can reveal which apps you use. Store it privately. This release writes backup format 17 and reads formats 1 through 17. The starter choice travels with the backup. Backups from before the floating drawer default to keeping the current app visible.

Choose **Backup & restore → Restore settings**, select a trusted backup and confirm replacement. Side Tab validates the format, version and values before offering to restore. Apps missing on the new device stay in the saved choices until installed. Background photos, notification data, recent history, permissions, service activation and automation scripts are excluded. Grant permissions separately on a new device.

## Build

> [!NOTE]
> The user guide describes **Side Tab 2.66 for Android**. The public source and GitHub’s generated ZIP and tar archives currently contain the app code for **2.29**. For 2.66, use the [standalone APK](https://github.com/vlad8110/android-side-tab/releases/latest/download/SideTab-tablet.apk). It uses the same Android Debug signing certificate as the 2.44 and 2.65 releases and has debugging disabled.

Install JDK 17, Python 3.9+, zsh, zip, Android SDK platform 36, build-tools 36.0.0 and current SDK command-line tools for lint. Set `ANDROID_SDK_ROOT` and `JAVA_HOME` if needed. For source versions with direct force stop, the first build downloads the [Shizuku API](https://github.com/RikkaApps/Shizuku-API) 13.1.5 from Maven Central and compile-time AndroidX annotations from Google Maven. `tools/shizuku.sh` checks SHA-256 digests and caches the dependencies under `build/`. The APK includes the Shizuku API license.

```sh
./build.sh                 # Core automation variant: SocialMenu.apk
./build-standalone.sh      # Recommended installer with app icon: release/SideTab-tablet.apk
./tests/run.sh
```

Both APKs disable debugging and use the version declared in `app/AndroidManifest.xml`. Open the core variant through its exported activities. It has no launcher icon. The standalone Side Tab app icon always opens setup, where **Open shortcuts** previews the panel without overlay access.

Builds use the configured keystore or an ignored local debug key in `.local/`. To update an existing installation, use its original signing identity. The signing variables are `SIDE_TAB_KEYSTORE`, `SIDE_TAB_KEY_ALIAS`, `SIDE_TAB_STORE_PASSWORD` and `SIDE_TAB_KEY_PASSWORD`. Never commit signing keys. Both variants share a package name and must use the same certificate to update one another.

## Verification

Use disposable emulators only. The runner clears test data and installs fixtures. It refuses physical-device serials. Replace the example serial with one from `adb devices`.

```sh
./build.sh
./build-standalone.sh
./checks/build.sh
./checks/fixtures/build.sh
./tests/run.sh
./tools/lint.sh
python3 checks/run.py --serial emulator-5580
python3 checks/run.py --serial emulator-5580 --portrait --only TabletLayoutCheck SearchCheck
python3 checks/run.py --serial emulator-5580 --landscape --only TabletLayoutCheck SearchCheck
```

Results go to `checks/build/results/` and lint reports to `build/reports/lint/`. Test coverage depends on the source version. Emulator checks do not certify physical-device power policies, signing identity, personal MacroDroid scripts or hardware buttons.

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
| Social / Notes (formerly Socials) | `dev.vlad.socialmenu.MenuActivity` | `dev.vlad.socialmenu.OPEN_SOCIAL` |
| Productivity / Reading (formerly Dev) | `dev.vlad.socialmenu.DevMenuActivity` | `dev.vlad.socialmenu.OPEN_DEV` |
| Tools / Work (formerly Settings) | `dev.vlad.socialmenu.SettingsMenuActivity` | `dev.vlad.socialmenu.OPEN_SETTINGS` |
| Notifications | `dev.vlad.socialmenu.NotificationsMenuActivity` | `dev.vlad.socialmenu.OPEN_NOTIFICATIONS` |

For location suggestions, prefer Launch Activity. A broadcast alone may lack foreground location access.

The foreground instrumentation check exercises both mappings with a disposable MacroDroid fixture, including repeated button presses, rejection of a sender without the permission, and the full-screen opt-out.

When a mapped shortcut opens a card, a two-part rocker appears at the screen edge. The pressed half lights red. The built-in mappings use Volume Up for the Social / Notes and Productivity / Reading folders and Volume Down for Search, the main card and Notifications. For a different mapping, send a string extra named `volume_key` with value `up` or `down`. Unassigned shortcuts show a neutral rocker. It follows screen rotation and stays still with animations disabled. Side Tab shows one marker per delivered shortcut action.

On the Galaxy Z Fold8 (SM-F971 family), the initial position and length follow the [folded and unfolded device diagrams in Samsung’s user manual](https://content.etilize.com/User-Manual/1089674910.pdf#page=6). To match your handset by eye, open **Tab behavior → Align volume marker**, align the seam and tap **Save position**. The cover and inner screens remember separate positions.

Renaming a group preserves its component and stored membership. MacroDroid continues to handle other button gestures. Back returns from groups/history/notifications to the main panel, cancels app picking, or steps out of snooze editing. Back on the main panel and outside taps close the panel. Launching an app closes the cards.

See [GitHub Releases](https://github.com/vlad8110/android-side-tab/releases) for downloadable builds and the [changelog](CHANGELOG.md) for version history.
