# Face It release gates

Face It is pre-release. The binding scope is AGENTS.md §24–24.2: Wallpapers,
Widgets and Icons. Build success and emulator screenshots are engineering
observations; physical-device acceptance and owner approval remain release gates.

## Current product acceptance

- Wallpaper search, favourites, credit display, portrait previews, crop/compose,
  saved scenes, import/export and Home/Lock/Both application work offline.
- Icon pack defaults and per-app overrides persist; material renders keep original
  app identities, apply in optional Face It Home, and export PNG assets.
- Clock Studio renders actual native widgets: analog/digital/hybrid/mechanical/
  flip-inspired, numeral families, timezone/12–24-hour settings and per-instance
  persistence. Battery is a periodic snapshot; calendar shows a local month;
  photos use private imported images. No personal calendar access is implied.
- Legacy tools have no production destinations. Existing Vault files retain a
  conditional recovery/export route; data is not deleted by the scope revision.

## Required checks before production

1. Build debug and minified unsigned release, run unit tests, Lint and catalogue
   audits. Review the exact commit and actual APK, not only source descriptions.
2. Exercise light/dark, large type, narrow displays, TalkBack, offline persistence,
   permission cancellation, storage failures, process death and app upgrades.
3. Install on API 26 and current Android phones, including low-memory and Samsung
   devices. Verify wallpaper crop, imports/corrupt files, applied Home/Lock output.
4. Test explicit HOME-role consent, installed-app enumeration and launch, icon
   changes, clock tap actions and switching back to the prior launcher.
5. Test widget placement/configuration cancellation, independent instance styles,
   resize, restoration, timezone/time/date changes, battery refresh and photo loss.
   Measure rendering, frame time, startup, memory, battery and thermal response.
6. Verify actual artwork provenance/attribution, generated disclosure, APK size,
   permissions, backup policy and recovery/export for preserved legacy data.
7. Provision protected release signing outside source control. Verify signature,
   installation and upgrade on target devices. CI's unsigned APK is not a release.
8. Review built screenshots and physical-device behavior with the owner and obtain
   explicit premium-design approval before advertising integration. No ad SDK or
   live identifiers are included. Validate current Amazon eligibility, privacy,
   store/device compatibility and obtain owner approval before publication.

Do not revive cancelled dialer, keyboard, SMS, charging or unrelated tool scope.
Do not claim universal launcher icons, true interactive 3D or continuous widget
second-hand/flip animation. Native iOS is a separate unimplemented platform.
