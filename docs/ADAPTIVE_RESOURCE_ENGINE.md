# Adaptive resource policy

Face It uses bounded static Canvas rendering for wallpapers, icon materials and
widget finishes. Native TextClock and AnalogClock own visible time updates;
battery/calendar snapshots use Android widget updates, with no polling service,
wake lock or background animation loop.

The wallpaper destination's Display & resources sheet saves Essential, Balanced
and Immersive profiles and a Static/Subtle motion preference. Essential or Static
disables shared glass press motion and its contact shadows. All profiles respect
Android animation scale, battery saver and thermal signals while the app is open.
Balanced and Immersive currently use the same bounded renderer; Immersive does
not imply an implemented interactive GPU or 3D scene.

Catalogue thumbnails use a byte-bounded bitmap cache. Full images are sampled
before decoding; wallpaper output and widget/icon raster sizes are bounded.
Imports retain their originals in private storage. Hidden features have no
continuous renderer; artwork requires no download or network request.

Before release, measure startup, scrolling, decode peaks, repeated editor changes,
widget resize and foreground/background transitions on low-memory and target
manufacturer devices. CI and static source inspection do not prove acceptable
battery life, frame time or thermal behavior on physical hardware.
