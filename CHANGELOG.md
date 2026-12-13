# Release notes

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
