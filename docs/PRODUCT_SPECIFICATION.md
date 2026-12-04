# Face It product specification

AGENTS.md §24–24.2 is the governing brief. Wallpapers, Widgets and Icons are the
only production pillars. Prior broad tool-suite specifications in `history/`
are superseded; do not restore their navigation or unrelated tools.

## Wallpapers

Immersive native browse, local search/categories/favourites, complete credits and
licence links, full-size preview/crop/apply and contextual imported/saved designs.
Choose Home, Lock or Both explicitly. Composition sources, object placement,
lighting and materials remain independent. New wallpaper selection starts from
a plain photo; the composition editor can add supported layers. Keep imports in
private storage, validate them and bound decoding. Preserve originals and user
snapshots. There are no mandatory accounts or runtime catalogue downloads.

Expand with reviewed original or rights-verified portrait art: glass/crystal,
sculptural forms, luxury materials, nature, cities/architecture, original sporting
art, cute animals, floral/jewellery, technology and geometry. The owner has
re-authorized animal collections in §24. A target collection is not shipped
content until files, dimensions, hashes, thumbnails and provenance are verified.
The old historical PNG pack remains cancelled.

## Widgets and flagship Clock Studio

Clock families: analog, digital, hybrid, mechanical-inspired and flip-inspired.
Configure material/frame, foreground/background/gradient, numeral family,
light/dark hands, 12/24-hour, timezone, date/battery and tap action independently.
Use Western Arabic, Eastern Arabic or Roman dial numerals. A native live preview
and real AppWidget instances must use the same settings and renderer.

Clock hands and digital time are native time-aware views. Do not imply continuous
second-hand or flip animation. Before Android 12, non-local analog timezone
requests use an explicit live digital fallback. AppWidget placement/resize is
owned by the launcher; unsupported pin requests give manual instructions.

Battery means a periodic local snapshot, month calendar means a permission-free
month grid, and photo widgets copy chosen images privately before placement.
Additional agenda integrations require consent and a real supported data flow.
Per-instance preferences, widget restore/deletion and time/date changes must be
handled without a persistent service or renderer loop.

## Icons

A shared layered material engine supports clear, frosted and tinted glass,
crystal, pearl, satin, ceramic, marble, brushed metal, gold, graphite and matte.
Independent controls cover colours/gradient, shape/corners, opacity, edge
reflection, shadow and simulated raised depth. Retain recognizable app identity.
Persist pack defaults plus per-component overrides; reset an override without
resetting the pack. Render styles in optional Face It Home and export PNG assets.
Never claim universal application to another launcher's UI.

Face It Home remains optional, activated only by Android's consent flow, with a
clear route back to Home settings. Clock Studio can match its material to the
installed Clock application's icons where an exported launcher entry exists.

## Experience, safety and release

Use native Compose, shared surfaces, contextual tools, accessible controls and
large-type layouts. Honour reduced motion and Essential/Balanced/Immersive policy.
Keep bitmap sizes bounded and initialize features only when used. No dead controls,
mock system integrations or web dashboards. Preserve old data; expose Vault
recovery only for existing records, authenticated by the device credential.

Complete real assets, rendering/application, persistence and compatibility before
monetization. Advertising requires explicit premium-design approval and later
consent/provider review. Publication requires owner approval, protected signing,
store eligibility and actual target-device installation. See RELEASE_GATES.md.
