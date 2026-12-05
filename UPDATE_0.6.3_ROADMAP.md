# Elections Mod 0.6.3 — Roadmap

## Stage 1 — Calendar, parliament, political directory (prepared)
- x1/x2/x3 = 1/2/3 in-game days per real second.
- Lock completed parliamentary election screens until the next election.
- Persistent chamber colors for player and AI parties.
- Scrollable party, opposition, rating, relations, and leaders lists.
- Localized party names in news.
- Add the supplied mod logo.

## Stage 2 — Legacy cleanup, replacement flags, and portraits (prepared)
- Completely remove the obsolete ballot and voting-booth inventory objects, their registries, models, textures, loot resources, and translations; keep election voting mechanics in the election screens.
- Remove all Alex and Steve head/full-body portrait files and references.
- Import the supplied flag pack and regenerate the multiplayer TAB flag atlas.
- Add selected lighter male portraits to Brazil's mixed Latino/Brazilian portrait pool.
- Generate NPC politicians at an approximately 85% male / 15% female ratio.
- Make clean-shaven male portraits the default (about 85% of generated male portraits), with facial hair available occasionally.

## Stage 3 — Item and character interface (prepared)
- Reduce the Publicity screen size so its content fits.
- Replace the New Life item model with one matching the other item models.
- Move the profile card toward the centre and show name, age, gender, ideology, party, and office.

## Stage 4 — Nation selection (prepared)
- Group the nation picker by Europe, Asia, Africa, Middle East, Caribbean, Central America, South America, North America, Oceania, and unlocked autonomies.
- Add scrolling to regional country lists.

## Stage 5 — Dynamic party creation (prepared)
- Every 10–13 in-game years, roll a 30% chance to create a party.
- Record its founder, founding members, ideology, purpose, and reason for formation.
- Announce the formation in news and add the party to the live political directory and polling projection.

## Validation boundary
The requested 0.6.3 code and resources have been prepared. A release must still pass the full Forge Gradle build, GitHub Actions, and in-game checks in single-player and multiplayer. Do not mark the release as fully validated before those steps pass.
