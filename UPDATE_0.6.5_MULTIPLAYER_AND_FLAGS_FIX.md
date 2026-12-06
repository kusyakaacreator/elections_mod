# elections_mod 0.6.5 — multiplayer election isolation and flag-source fix

## Multiplayer country election isolation

- Every playable country is stored under its own SavedData key (`elections_mod_calendar_<nation>`).
- Each calendar writes its country namespace into its save. Loading a mismatched namespace is rejected instead of reusing another country's `hasElectionCompleted`, election date, candidate list, or parliamentary state.
- Player-specific actions are routed through the country from that player's saved character profile. Candidate registration, election menus, votes, parliamentary state and sync recipients are restricted to the matching country.
- Calendars are ticked through the persistent country index; a country calendar advances only while a player from that country is online.
- Players in the same country intentionally share one national election; players in different countries use separate elections.

## Flag texture source

- Removed the `nation_flags` bitmap font JSON and both atlas PNG copies.
- Character creation and nation selection resolve one standalone file per nation: `textures/gui/flags/<nation_id>.png`.
- The tab list now shows the localized country name instead of a tiny bitmap glyph, because Minecraft's tab-list name component cannot directly draw arbitrary PNG textures. The in-game country-selection screens use the individual flag textures.
- Updated the integration test to require every nation to resolve to its own readable 96x64 PNG and to reject any remaining `nation_flags` atlas resources.

## Validation boundary

- Added regression tests for distinct per-country SavedData keys, same-country shared keys, persistent country indexing, and invalid nation IDs.
- Added flag resource tests for every PoliticalData.Nation value.
- A full ForgeGradle build still needs to be run in GitHub Actions; this environment cannot resolve `services.gradle.org` to download Gradle 8.8.
