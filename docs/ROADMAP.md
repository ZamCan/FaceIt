# Face It production roadmap

The binding scope is AGENTS.md §24–24.2: Wallpapers, Widgets and Icons only.

## Current implementation to validate

1. Three native destinations and contextual imported/saved wallpaper designs.
2. Shared twelve-material icon/widget renderer, pack and per-app styles,
   optional Home application and PNG export.
3. Native Clock Studio families, per-instance design storage, timezones/formats,
   dial numerals/hands and supported tap actions; calendar, battery and photo
   widgets share the real configuration/placement path.
4. Offline wallpaper search/favourites, complete credits, preview/crop/application,
   persistent scenes and reversible editing.
5. Existing-data preservation and conditional authenticated Vault export.

A code path is not acceptance evidence. Build, unit tests, Lint, native
RemoteViews inflation, placement and screenshots must pass for the final source.

## Remaining acceptance and content work

- Complete and record native widget pin/resize/restore/timezone tests and optional
  HOME role/app-launch/icon tests across API 26 and current Android versions.
- Review built screens in light/dark, small widths, large type and TalkBack.
- Expand the actual portrait wallpaper collection with reviewed, provenance-verified
  assets from the approved §24 categories. Do not revive the cancelled old pack.
- Measure startup, rendering, memory, battery and APK footprint on target devices.
- Complete data failure, cancellation, storage pressure and upgrade checks.
- Obtain premium-design approval before any advertising implementation.
- Configure durable protected signing and verify target stores/devices (including
  actual Amazon distribution eligibility) before owner-approved publication.

Dialer, keyboard demos, SMS, Vault and charging are retired product areas, not
future production pillars. Recovery code is retained only to preserve user data.
