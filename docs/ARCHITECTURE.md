# Face It Android architecture

Native Kotlin/Compose, API 26+, offline first. `FaceItApp` delegates to the
three-pillar `FaceItProductionApp`; the former workspace is retained privately
for migration compatibility, not exposed as a production destination.

- `materials/SurfaceStyle` is a serializable independent material model.
  `SurfaceRenderer` is the common bounded static Canvas renderer used by icons
  and native widget frames/dials. No new runtime dependency or GPU loop is needed.
- `icons/AppIconStore` keeps pack defaults and per-component overrides in private
  preferences. `AppIconRenderer` frames original app emblems. `IconStudioScreen`
  edits and exports; optional `FaceItHomeActivity` reads the same store on resume.
- `widget/ClockDesign` models content, clock family, surface, numeral/hand,
  timezone, format, indicators and tap action. `ClockDesignStore` preserves old
  style preferences and stores new designs per instance. `ClockWidgetViews`
  builds both native preview and actual RemoteViews. Time is native TextClock /
  AnalogClock; battery and calendar content refresh at bounded intervals and on
  relevant system events. Photo files remain in private imported-artwork storage.
- `WidgetPlacement` uses a user-consented pin request and a per-request saved
  profile token. The explicit provider callback verifies widget ownership.
  Configuration, resize, restore and deletion retain per-instance ownership.
- `data/PersonalEnvironment`, `CompositionLibrary` and `WallpaperComposition`
  retain independent sources, placement, lighting, names and local snapshots.
  The same wallpaper renderer serves preview and Android application.
- `ui/GlassSystem` observes battery/thermal/animation signals. Theme content colour
  is explicitly provided for translucent custom surfaces in light and dark modes.

Retired tool code and preferences are kept until data migration permits removal.
Only a conditional existing-Vault recovery route is exposed. No InputMethodService,
new dialer role, ad SDK, mandatory network service or mandatory account is added.

Run source/catalogue/integrity checks, Gradle tests, debug and unsigned release
builds, Lint and emulator flows. Physical-device, signing and publication gates
remain separate; consult VERIFICATION.md and RELEASE_GATES.md for evidence.
