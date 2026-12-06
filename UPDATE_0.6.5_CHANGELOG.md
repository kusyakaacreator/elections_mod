# elections_mod 0.6.5 — Multiplayer country isolation

## Implemented in this source update

- Separate saved political calendars by nation. Election and parliamentary timers advance only while a player from the matching nation is online.
- Unique player-owned party identities keyed by owner UUID. Players sharing a nation can register different parties even when they select the same generated party token.
- Server-side nation checks for candidate registration, voting, political actions, publicity, domestic party directory data, and election state synchronization.
- Country-level NPC mode in the third New Life setup step: Keep or Disable. The selected policy is stored with the country's political simulation.
- Foreign player election outcome news: wins and losses are written to other active player countries. Foreign party congresses and routine domestic political notices are not syndicated.
- Read-only spectator view for another connected player's active election, with a list showing active, not-yet-held, and finished election states.
- Player-specific government-system preference and office label; another player's preference is not copied into the profile.
- Country-change cleanup for the player's old party and candidate history; old political results are cleared when the last active profile leaves that country.
- Calendar speed arithmetic applies pause and x1–x5 without silently limiting x4/x5 to x3.

## Validation performed

- Eight standalone Java smoke tests passed: calendar rates, parliamentary seat math, vote math, executive election timeline, parliamentary colors, nation election data, political data, and portrait data.
- Seven locale JSON files parse and contain identical key sets.
- Project paths, resource files, and ZIP archives are checked by the packaging step.

## Validation not yet performed

- A complete ForgeGradle 8.8 build and Minecraft client/server multiplayer smoke test have not been completed in this environment. The Gradle wrapper could not resolve `services.gradle.org` (DNS failure). GitHub Actions should be used for the full Forge build after upload.

## Compatibility notes

- Mod ID remains `elections_mod`; Minecraft 1.20.1; Forge 47.2.0; Java 17.
- Mod version is `0.6.5`.
- Country calendar save data is versioned and migrated when loaded. Back up existing worlds before testing this update.


## Supplement fix — country election isolation and flag textures

- Added an explicit `calendarNationKey` to every country SavedData. Country-scoped actions validate the player profile against that namespace before opening elections or registering candidates.
- Added regression coverage for distinct national calendar keys, a persistent multi-country index, and same-country sharing. This ensures a completed Finland election cannot set Barbados' `hasElectionCompleted` flag.
- Removed the `nation_flags` bitmap atlas resources. The nation picker and character creator use only separate per-country PNG files; the player list uses a translated country label instead of a font-atlas glyph.
- Added an integration test requiring one valid 96x64 standalone PNG for every selectable nation and asserting that the atlas files are absent.
