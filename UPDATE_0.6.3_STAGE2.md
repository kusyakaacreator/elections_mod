# Elections Mod 0.6.3 — Stage 2

## Removed legacy voting inventory objects
- Completely removed the ballot item and the voting-booth block/item from the registries.
- Removed the block class, block/item models, blockstate, loot table, textures, and language keys.
- Updated the creative tab icon to use the Elections item.
- Election and referendum voting mechanics remain available through their dedicated screens and network packets.

## Portrait cleanup and Brazil
- Removed the old Alex and Steve head/full-body portrait textures and all source references.
- Reserved selected lighter, clean-shaven male portraits for Brazil.
- Brazil now uses a mixed Latino + selected lighter male pool for both age groups.
- NPC politicians are generated with an 85% / 15% male-to-female probability.
- Generated male politicians receive clean-shaven portraits in at least 85% of draws; moustache/beard variants remain available occasionally.
- Those reserved portraits are excluded from the generic pool and do not leak into other Latin American nations.

## Flag pack
- Imported all 77 supplied flag images (96x64).
- Updated shared regional flags for Belgium, Luxembourg, and Switzerland in both language variants.
- Regenerated the TAB bitmap font atlas from the new flags in PoliticalData.Nation order.

## Validation
- Added checks for Brazil's mixed portrait pool and isolation of Brazil-only portrait choices.
- All supplied flag files were validated as 96x64 PNG images.
- Full Forge build still needs to be run in GitHub Actions / a network-enabled Gradle environment.
