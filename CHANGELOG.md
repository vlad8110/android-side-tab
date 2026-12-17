# Release notes

## 2.29-android (37)

> [!IMPORTANT]
> On **AINOTE 2**, the default **Mail** icon opens email account setup. Select **Mail → Mail details** in the activity picker to open your mail. For an existing shortcut, hold the icon and choose **Change launch target → Mail details**. [Full instructions](README.md#open-mail-on-ainote-2)

- Choose the normal app launch or an exported activity for Favorites and folders. Change the target later by holding the shortcut. Settings backups preserve these choices.
- Keep the third row of suggestions visible on short screens and use one line for Search labels when larger system text needs more room.
- Give Favorites a taller card that fits all twelve slots and the four recent apps together. Use the available screen height and compact the rows in landscape, including in E Ink mode.

## 2.28-android (36)

- Keep the open Search card, typed query and scroll position when MacroDroid sends a second launch after a Volume Down hold. Releasing the button no longer replays the volume marker.
- Ignore delayed Search actions for two seconds after releasing a successful hold, even if you have already exited Search. A new physical press resets the delay.

## 2.27-android (35)

- Add a **Search** label beside the other top tabs and restore the previous E Ink icons.
- Check apps in **Suggestions** to exclude them from automatic recommendations. They remain searchable by name. Settings backups include the exclusions.
- Add an optional 350 ms Volume Down hold in **Tab behavior**. It uses the accessibility key filter while enabled and leaves key handling to Android and existing macros.
- Restore an edge window lost during a screen change and recover when a drawer close animation is interrupted.

## 2.26-android (34)

- In E Ink mode, use gray for icon areas that would blend into white paper.
- Choose **Larger icons** and **Hide icon labels** independently in **Appearance**. Both settings work in E Ink and are included in settings backups.
- Show up to twelve suggestions in three rows of four. Short screens use a more compact layout, and the grid still scrolls when needed.

## 2.25-android (33)

- Tap the magnifying glass beside Alerts or Favorites to see suggested apps or search by name. The same control works in E Ink.
- Rank suggestions by time of day and recent usage. Optional approximate location helps Search learn which apps you open nearby. Turn it off in Permissions to clear saved area counts.
- Open Search directly from MacroDroid with **Side Tab – Search** or `dev.vlad.socialmenu.OPEN_SEARCH`. Assign it to an existing Volume Down hold without changing other gestures.

## 2.24-android (32)

- Show **Icon packs** as soon as the picker opens in standard and E Ink modes. Choose a pack by name and browse or search its icons for folders, app shortcuts and Favorites.
- Read raw XML catalogs from pack assets as well as Android resources. Show a message when no compatible pack is installed.

## 2.23-android (31)

- Reorder folders in **Side Tab → Folders** by dragging the six dots or tapping them to move a folder up or down. The main card uses the same order.
- Show the app count directly under the folder name in both standard and E Ink modes. Tap the icon to change it or **+ Add apps** to add shortcuts.

## 2.22-android (30)

- Rename built-in and custom folders, change their icons and see app counts in **Side Tab → Folders**.
- Select multiple apps in **Add apps** and add them together. The picker preserves selections across searches and screen rotations and skips apps already in the folder.

## 2.21-android (29)

- Open **Folders** in setup to add folders or remove them with confirmation. Built-in folders can be restored with their shortcuts intact. Removing a custom folder leaves installed apps and Favorites alone.
- Shorten setup to six sections with Start or Stop and Open shortcuts at the top. Each section has a Back button.
- Include removed built-in folders in settings backups. Earlier backups restore all built-in folders.

## 2.20.2-android (28)

- Replace phone wallpaper matching with **Choose wallpaper** for all cards. The selected image stays on the device and can be replaced or removed.
- Switch between AMOLED Black and a saved photo without losing it. E Ink mode keeps its white background. Earlier matching preferences fall back to black.

## 2.20.1-android (27)

- Restore the flat, full-size icons from 2.19 in Favorites, folders, Recent Apps and notifications. Custom icons, icon packs and notification badges still work.

## 2.20-android (26)

- Pause notification capture on Stop and clear on-screen alerts when the listener disconnects. The alerts-first preference still controls the edge handle.
- Open the item shown by a notification’s original activity action when available. Hold to roll a snooze duration, select a custom time or manage the app’s notifications in Android.
- Keep the active folder in view and let a right swipe at the start of its strip navigate back. Mark unavailable Favorites and require an explicit replacement or removal.
- Add the Favorites pencil, app icon choices, compatible launcher icon packs and format 7 settings backups.
- Show four recent apps on the main card and scroll through eligible apps from the last seven days in the expanded view. Hold for App info and Force stop.
- Choose AMOLED Black or Match phone wallpaper. Floating cards use artwork shared by the active wallpaper and fall back to black. Full-screen matching uses Android’s wallpaper. Add subtle tile edges outside E Ink mode.

- Switch the top-right button from Alerts on the main card to Favorites on notifications and folders. Returning to Favorites leaves pending alerts untouched in all display modes.
- Use equal compact controls on all cards, with centered app grids and press-and-hold folder editing. Saved icons, names, badges and folder ordering are retained.
- Increase the card height by 14% where the display allows it, and expand Favorites to three rows of four. Settings backups include all twelve slots and remain compatible with older backups. The same layout supports black-and-white E Ink mode.

- Let notification preview rows grow with their text in E Ink mode, fixing cut-off lines at larger font sizes.
- Show each notification preview’s received time using the device’s clock format, with a date for older alerts.
- Map Volume Down to **Side Tab – Main card** in MacroDroid with Launch Activity (`ShortcutMenuActivity`). This opens shortcuts even when notifications are waiting.
- Fixed blank gray icons for Hevy and other apps using adaptive Lawnicons in notifications, shortcuts, and folders.
- Tap a folder with one available shortcut to launch it directly. Hold and release to open the folder for editing, or drag to reorder. Each folder has one **+ Add app** button.

## 2.19-android — code 25

- Add an optional E Ink palette in setup using the AINOTE 2 white-paper recommendation. Settings backups include the switch.

## 2.18-android — code 24

- Swipe between the main card, folders and Notifications. Tap the edge tab to open waiting notifications directly, or disable that shortcut in setup. Settings backups include the new switch.

## 2.17-android — code 23

- Map the Fold8 volume rocker on each physical display, independently of the drawer. Adjust either screen from setup. Mapped volume shortcuts light the corresponding half red, including after screen rotation.

## 2.16-android — code 22

- Show a brief rocker-shaped indicator when a mapped shortcut opens a card, including when the drawer is already open. Ordinary volume changes, drawer taps and setup previews do not trigger it.

## 2.15-android — code 21

- The floating card slides out from the right edge with the edge tab attached. Tap the tab to retract the drawer. Back from the main card and tapping outside also slide it closed. Android’s reduced-motion setting applies in both directions.

## 2.14-android — code 20

- Create custom app folders from setup and access them from the floating card or full-screen preview. Folder names, contents, icons, and order are included in backups.
- Tap the attached left handle on a subcard to return to the shortcuts card. Card entry motion respects Android’s animator duration setting.

## 2.13-android — code 19

- **Match phone wallpaper** follows artwork shared by the active home wallpaper on floating cards. Fold Wallpapers 2.1 supplies an image for each screen and orientation.
- For wallpapers without shared artwork, the floating card follows Android’s wallpaper colors or stays dark if none are available. Full-screen matching still displays the system wallpaper.
- Setup shows the active source. Matching keeps your saved photo and requires no new permission.

## 2.12-android — code 18

- Turning on **Match phone wallpaper** turns off **Solid dark cards**, and vice versa. Both can be off to show the saved photo or dark default.
- Saving a new photo switches off both modes. Cancelling or choosing an unreadable image leaves settings unchanged. Monochrome still takes precedence.
- Preserve the visible solid dark style when older settings or backups have both modes on. Switching modes keeps the saved image.

## 2.11-android — code 17

- With the tab running and **Keep current app visible** on, existing MacroDroid button mappings open their assigned folder or Notifications in the same floating window as the edge tab. Back returns to the floating main card.
- Add optional MacroDroid broadcasts to open a folder, Notifications or the main card without briefly pausing the current activity. They require MacroDroid's signature permission and an unlocked device. See [button mappings](README.md#button-mappings-and-navigation).
- Keep the full-screen setup preview and the Launch Activity fallback when the tab is stopped or floating mode is off. No new permission is requested.

## 2.10-android — code 16

- Enable Keep current app visible by default. The edge tab opens a compact overlay that keeps the existing app on screen. Folder editing, app picking and Notifications stay in the overlay.
- Add a near-black card with a thin gray outline. Turn off Keep current app visible to use a full-screen backdrop with navy shading above and burgundy below.
- Match phone wallpaper uses wallpaper colors on the floating card and one continuous home wallpaper in full-screen mode. Darken the controls and system bars for readability. Android controls the crop.
- Keep the card clear of system bars and cutouts in portrait and landscape. Outside taps still close the panel.
- Backups now include the floating mode switch. Older backups restore with the switch on. Keep saved photos, solid dark and monochrome settings. No additional permissions are required.

## 2.9-android — code 15

- Add optional home-screen wallpaper matching. Android displays the wallpaper without granting access to its image file. Switching matching off restores the saved photo or wallpaper colors.
- Let each folder use a built-in symbol, an installed app icon or the automatic first-app icon. Tap the icon beside the folder name to choose.
- Share the same Back arrow and touch area across folders, Notifications and pickers. Back steps out of snooze editing one screen at a time.
- Add manual settings backup and confirmed restore using Android Files. Backups omit photos, notification data, usage history and permissions.
- Refresh expanded Recent Apps on entry. Identify the home launcher so Settings can appear in history. Recheck Usage Access before displaying refreshed shortcuts.

## 2.8-android — code 14

- Replace all-files wallpaper access with the Android photo picker and a private scaled image. Add Remove background, wallpaper-color fallback, solid-dark and monochrome controls.
- Disable debugging in both APK variants; keep standalone setup reachable from the launcher icon. Signing configuration is unchanged and remains owner-managed.
- Keep snooze Back reachable in landscape and retain unfinished custom snoozes across recreation.
- Add accessible move/edit/remove actions alongside drag gestures.
- Bound new retained captures to 256 without discarding alerts: overflow remains in Android and counts stay combined. Preserve existing saved history and skip unchanged idle ledger serialization.
- Make instrumentation reproducible with disposable fixtures, explicit grouping, listener rebinding and updated layout/favorite assertions. Add real-picker, persistence, landscape, accessibility and capacity regression checks.
- Resolve lint findings and obsolete API calls; retain only narrowly documented native framework compatibility overrides.

## Earlier versions

- **2.7 — code 13:** Fit four complete notification rows before scrolling, including fractional display densities.
- **2.6 — code 12:** Persist independent group and Favorite drag order; keep Notifications at the far right.
- **2.5:** Use phone wallpaper with a neutral 20% black tint and neutral borders/headings. This permission-based wallpaper behavior is superseded by 2.8.
- **2.4:** Darken the wallpaper surface with a stronger black overlay.
- **2.3:** Introduce smoked-glass styling, shared icon surfaces and the red notification badge.
- **2.2:** Use four icons per row, four Favorites and four Recents; remove the extra Folder and heading. Hidden fifth-slot/folder preferences remain preserved.
- **2.1:** Introduce an editable fourth Folder, subsequently removed from the visible UI in 2.2.
- **2.0 — code 6:** Introduce shared compact navigation, editable groups, Favorites, wallpaper styling and standalone setup. Historical emulator verification for this version did not certify later versions.
