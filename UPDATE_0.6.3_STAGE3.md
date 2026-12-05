# Elections Mod 0.6.3 — Stage 3

## Interface refinements
- Reduced the Publicity screen to a compact 480x340 panel (bounded by the current screen size), with ten options per page and separate daily / campaign pages.
- Changed the New Life item model to the same generated-item style used by the other inventory items.
- Reworked the HUD profile card toward the centre-left, showing the character name, age, gender, ideology, party, and office when applicable.
- Party names in the profile HUD now use the shared localized party-name resolver, including parties created dynamically during a campaign.

## Nation selection by geography
- Added separate picker categories for Europe, Asia, Africa, Middle East, Caribbean, Central America, South America, North America, Oceania, and unlocked autonomies.
- Added mouse-wheel scrolling for large regional country lists.
- Reused the already imported national flags in the region picker.

## Dynamic political parties
- The world calendar stores the next party-formation check date in world save data.
- After a randomized interval of 10–13 in-game years, the simulation rolls a 30% chance to form a new party.
- A generated party receives a localized name, founder, 4–6 founding members, ideology, purpose, formation reason, rating, opposition position, party colour, and leader record.
- Formation details are stored in the political news journal and announced to online players.
- Newly formed parties are included in the party directory and current polling projection, even before they have a parliamentary election result.
- Dynamic party names are resolved in the HUD, Parties screen, election screens, parliament results, and news journal.

## Compatibility and fixes
- World save calendar schema version advanced to 14; legacy saves without a party-formation date receive a safe date ten in-game years after their current date.
- Updated the save compatibility test to expect the currently supported x1–x3 speed range and 20-tick calendar progress.
- Added tests for the 30% party-formation chance, the 10–13 year interval, and geographic nation categorization.
- Added scrolling to parliamentary results in the Parties item so large party lists are not cut off.

## Validation boundary
- Pure-Java smoke checks passed for region mapping, all selectable nation name/portrait pools, x1/x2/x3 calendar progress, party-formation probability and intervals, parliament seat totals, vote normalization, and referendum arithmetic.
- All seven language JSON files parse and have the same 641 keys.
- The New Life model JSON parses successfully.
- Full Forge/Gradle compilation and in-game validation are still required. The local environment could not download the Gradle 8.8 distribution from services.gradle.org (DNS/network unavailable).
