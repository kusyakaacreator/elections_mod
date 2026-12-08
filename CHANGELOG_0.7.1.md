# Elections Mod 0.7.1

Minecraft 1.20.1 / Forge 47.2.0

## Character creation and interface
- Added previous/next controls for first name, surname, ideology, portrait, birthday day and month.
- Added portrait preview and a Minecraft player-skin portrait option. The skin portrait is resolved through the multiplayer player list when its owner is connected.
- Random portrait selection now shuffles general portraits first and reserves country-specific suffixed portraits for the end of the list.
- Added a party-colour selector and visible swatch to character creation. Colours are reusable between countries, but are reserved within a country's party roster. The palette has 24 distinct colours.
- Added a third game-setup screen after character creation. It contains NPC, AI-voting, party-count (2–20) and candidate-signature settings.
- The New Life parliamentary-seat screen can be dismissed with Esc. The creator and election-related screens use compact dimensions intended for GUI scales 2, 3 and 4.

## Elections and politics
- The first executive election opens its registration period immediately after starting a political life. Registration now lasts 10 seconds.
- Executive and parliamentary election intervals use explicit country presets. Each selectable country/autonomy has a non-generic cycle entry; presidential/prime-ministerial and parliamentary periods are stored separately.
- Candidate signature requirements use small, medium and large country groups (30,000 / 50,000 / 100,000). Progress is accumulated over in-game days and depends on the player's political rating. The feature can be disabled in the game-setup screen.
- With signatures disabled and more than 12 parties configured, generated candidate lists are limited to 4–8 candidates, while preserving registered human candidates and keeping some weaker NPC candidates in the pool.
- NPC party ratings now include weaker parties, which can enter ballots with low expected support. Generated candidate ages are balanced around the requested half-at-or-under-48 target, including missing NPCs created for older saves.
- U.S. politics remains a two-camp system. Democratic parties are blue and Republican parties are red. Existing U.S. saves are normalized to remove duplicate NPC camp entries; player-owned parties are retained. U.S. candidate polling has larger bounded variation to make the contest more competitive.
- Coalition formation increases member relations. Coalition partners are excluded from debate challenges. Coalition breakup checks use a 9% pre-election chance and a 25% post-election chance.

## Debates and autonomy
- Expanded debate topics from four to eight, with four distinct topics selected for each two-minute debate.
- Esc hides the debate without declining it, cancelling it or resetting its round. When opened from the Parties screen, Esc returns the player to the Debates tab; the debate can be resumed later.
- Added/retained the Autonomy election viewer in the Elections menu and tightened its card layout for smaller GUI dimensions. The view shows the autonomy election schedule, candidates, support and available influence/switch actions.

## Compatibility and validation
- Saved calendar schema advanced to version 22; older saved calendars migrate forward.
- Updated the world-calendar save compatibility test to expect schema version 22.
- Standalone Java checks passed for nation election presets, political data, party-colour uniqueness and portrait selection/resources. Seven language JSON files parse and share 866 keys.
- Full ForgeGradle compilation and Minecraft runtime/UI testing were not completed here: the wrapper could not resolve `services.gradle.org` to download Gradle 8.8.
- The base repository contains no separate U.S. city catalogue. The requested reduction in U.S. cities is not implemented in this update; the relevant city/map data needs to be identified in the regional-map project or another source file.
