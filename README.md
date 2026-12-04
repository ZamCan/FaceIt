# Face It

**Personalise Your World.** Native Android wallpapers, widgets and icons by ZamCan.

The binding product scope is `AGENTS.md` §24–24.2. The app has three primary
destinations: **Wallpapers**, **Widgets** and **Icons**. It works offline without
an account. Advertising and publication remain owner-gated; no ad SDK is included.

## Product

- **Wallpapers:** 166 bundled designs: licensed photography and labelled generated artwork,
  offline search, categories, favourites, full-size preview, composition/crop,
  explicit Home/Lock/Both application, imported artwork and saved designs.
- **Widgets / Clock Studio:** real Android-hosted digital, analog, hybrid,
  mechanical-inspired and flip-inspired clocks. Material, numeral, hand,
  timezone, 12/24-hour, date and tap-action choices persist per placed widget.
  Battery snapshots, month calendars and privately imported photo widgets use
  the same rendering/configuration path. Calendar means a local month grid,
  not access to personal agenda data. Battery snapshots refresh periodically.
- **Icons:** a shared twelve-material renderer, pack defaults and per-app
  overrides, native previews, PNG asset export and application inside optional
  Face It Home. Original installed app emblems remain recognizable. Exported
  images require a launcher that supports custom image imports; Face It does
  not replace icons inside arbitrary third-party launchers.

Clear/frosted/tinted glass, crystal, pearl, satin, ceramic, marble, brushed metal,
gold, graphite and matte share colour, gradient, shape, opacity, reflection,
shadow and simulated raised-depth controls. These are bounded static renders,
not continuous GPU scenes. Clock time uses Android time-aware views; continuous
second-hand or flip animation is not promised. Custom-zone analog clocks use a
live digital fallback before Android 12.

## Existing data

The retired dialer, keyboard demo, SMS, Vault and charging studios are absent
from primary navigation. Their code and preference stores remain for migration
compatibility. When encrypted Vault records exist, **Previous data** exposes the
authenticated recovery/export flow. Imported artwork and saved scenes remain
available from Wallpapers. No keys or files are silently deleted or regenerated.

## Build and verification

JDK 17, Gradle 8.9 and Android SDK 35 are used by CI; min SDK is 26.

```sh
python3 tools/verify_sources.py
python3 tools/verify_catalogue.py
python3 tools/fetch_photo_pack.py --verify
gradle --no-daemon testDebugUnitTest assembleDebug assembleRelease lintDebug
```

CI retains `FaceIt-debug-apk`, `FaceIt-unsigned-release-apk`, test/Lint reports
and built-app screenshots. Unsigned candidates are not production releases.
Physical-device acceptance, target-store compatibility, durable release signing
and owner approval are required before publication. See [release gates](docs/RELEASE_GATES.md).

The active asset inventory is `app/src/main/assets/photos/photo_index.json`;
counts and rights come from verified files. New collection directions in §24
are curation targets until actual reviewed assets are present. The cancelled
historical drawn PNG pack must not be restored.

## References

- [Product specification](docs/PRODUCT_SPECIFICATION.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Design system](docs/DESIGN_SYSTEM.md)
- [Asset pipeline](docs/ASSET_PIPELINE.md)
- [Roadmap](docs/ROADMAP.md)
- [Verification](docs/VERIFICATION.md)

Earlier documentation is retained under `docs/history/` as superseded history.
