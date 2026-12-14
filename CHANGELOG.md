# Release notes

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
