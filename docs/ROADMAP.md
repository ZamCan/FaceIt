# Face It production roadmap

The binding scope is AGENTS.md §24–24.2: Wallpapers, Widgets and Icons only.

## Implemented vertical slices

1. Three native destinations and contextual imported/saved wallpaper designs.
2. Shared twelve-material icon/widget renderer, pack and per-app styles,
   optional Home application and PNG export.
3. Native Clock Studio families, per-instance design storage, timezones/formats,
   dial numerals/hands and supported tap actions; calendar, battery and photo
   widgets share the real configuration/placement path.
4. Offline wallpaper search/favourites, complete credits, preview/crop/application,
   persistent scenes and reversible editing.
5. Existing-data preservation and conditional authenticated Vault export.

Build, unit tests, Lint, native rendering, real placement and screenshots passed
for the recorded three-pillar baseline. See VERIFICATION.md for exact commits and
runs; repeat appropriate checks after changes.

## Remaining acceptance and content work

- Native pin, independent configuration and non-local timezone time accuracy pass
  on API 35. Extend to API 26/current physical devices, resize/restore, and optional
  HOME role acquisition, app launching and switching launchers.
- Review built screens in light/dark, small widths, large type and TalkBack.
- Continue portrait curation beyond the five reviewed originals now included among
  166 files. Keep provenance, measured dimensions, hashes and thumbnails.
- Measure startup, rendering, memory, battery and APK footprint on target devices.
- Complete data failure, cancellation, storage pressure and upgrade checks.
- Obtain premium-design approval before any advertising implementation.
- Configure durable protected signing and verify target stores/devices (including
  actual Amazon distribution eligibility) before owner-approved publication.

Dialer, keyboard demos, SMS, Vault and charging are retired product areas, not
future production pillars. Recovery code is retained only to preserve user data.
