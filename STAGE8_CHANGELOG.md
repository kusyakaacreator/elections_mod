# Elections Mod 0.6.2 — Stage 8

## Multiplayer and profile integration
- Added actual national flag glyphs to the multiplayer TAB player list using a generated bitmap font atlas covering all nation enum entries. The atlas PNG is stored under the bitmap-font texture path.
- TAB names refresh when a player logs in, creates a character, changes to an independent republic, or is migrated from Yugoslavia to Serbia.
- Player profile snapshots are copied back to world SavedData on disconnect; legacy profile fields receive safe defaults when loaded.

## Security and save compatibility
- Character creation now validates nation availability on the server. Crimea, Gagauzia, and Vojvodina cannot be selected by crafting a packet before the corresponding region is independent.
- World calendar date fields load through a guarded parser, falling back safely for blank or malformed values.
- Legacy day tick progress is converted then clamped to the supported range; stored speed remains clamped to pause or x1–x4.
- Player profiles migrate defaults for rating, news notifications, age, government system, ideology, birthday, and retirement age. NPC leaders also receive safe age, ideology, birthday, and retirement values before calendar ticks.

## CI
- Updated GitHub Actions to current Node 24-compatible major versions: checkout v7, setup-java v6, setup-gradle v6, upload-artifact v7.
- CI now explicitly executes `clean check build` and uploads the resulting mod jar.

## Verification note
- Added integration tests for all nation flag textures, tab glyph uniqueness, atlas dimensions, and server-side nation-selection policy.
- A full Forge Gradle build still requires GitHub Actions or a machine that can download Gradle 8.8 and Forge dependencies.
