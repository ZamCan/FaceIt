# Wallpaper pack: provenance and licence record

The active catalogue contains **166 wallpapers**: **148 licensed photographs**
and **18 generated artworks**. All masters and thumbnails are in `assets/photos/`
and referenced by `photo_index.json`. The cancelled historical drawn PNG pack
remains excluded. Generated work is labelled in the gallery and index.

## Collections

| Category | Files |
|---|---:|
| minerals | 37 |
| technology | 32 |
| luxury | 21 |
| ironwork | 16 |
| fashion | 15 |
| bracelets | 14 |
| diamonds | 14 |
| metalwork | 12 |
| portrait originals | 5 |
| Total | 166 |

The December 2026 portrait originals are Teal crystal ribbon, Porcelain magnolia,
Forest red panda, Ceramic football and Pearl archways. These are original
AI-generated compositions made with OpenAI image generation on December 4, 2026,
without third-party reference images. They were visually reviewed before inclusion.
The red panda is an illustration, the stadium and architecture are fictional,
and the football carries no team identity. They introduce crystal, sculptural
materials, floral, cute animal, sports and architecture subjects permitted by
the updated product brief. Each is 1024 × 1536; no upscaling is claimed.

The 13 earlier generated artworks remain individually identified in the index:
gold-script-monogram, black-diamond-macro, fluorite-cathedral,
damascus-steel-macro, turbine-hall, rose-gold-bangle-stack,
turquoise-pearl-cuff, sapphire-halo-ring, blush-silk, lilac-velvet,
coral-lacquer, pink-quartz-slab and amber-selenite-cave.

## Attribution and rights

The index carries creator, licence, licence URL, source, dimensions, byte size,
SHA-256, thumbnail reference, measured image statistics and provenance.
Photographic credits belong to their respective creators; generated images have
`synthetic: true`, `provider: generated` and explicit generation provenance.
The project's contribution to generated artwork is dedicated under CC0.

There are 36 CC0/public-domain records, 43 CC BY and 87 CC BY-SA records.
Share-alike obligations remain attached to the relevant photographs and their
adaptations, including exported composites where applicable. A composite does
not erase the underlying licence. Do not claim exclusive ownership of licensed
photographs. The gallery exposes credit and licence information before use.

## Reproducible checks

Run `python3 tools/fetch_photo_pack.py --verify` and
`python3 tools/verify_catalogue.py`. These verify hashes, sizes, attribution,
unique identifiers, referenced files and category coverage. Every master has a
bounded thumbnail. Existing photographs were sourced through Wikimedia Commons
and use their recorded source links; the fetcher accepts CC0, public domain,
CC BY and CC BY-SA only. New photography must pass resolution, entropy,
edge-detail and sharpness checks. Portrait orientation is explicitly supported.
Generated art is reviewed for composition, defects and identity, with measured
statistics recorded rather than pretending that photography gates prove its
artistic quality. Do not report additional assets until their files and records
pass verification.
