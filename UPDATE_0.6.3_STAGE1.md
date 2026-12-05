# Elections Mod 0.6.3 — Stage 1

## Included
- Calendar rate is x1 = 1 in-game day per real second, x2 = 2 days per second, x3 = 3 days per second.
- Legacy calendar progress is migrated to the new 20-server-tick progression. Saved rates above x3 are clamped to x3.
- Completed parliamentary election screens cannot be reopened before the next scheduled election. The historical results remain in the Parties item.
- Player party can cycle through a free parliamentary chamber color while a parliamentary election is active. Color is saved in world data. A speed change is synchronized to every connected client.
- AI party colors are assigned persistent palette indices.
- Party directory lists current party leaders in addition to historical presidential candidates. Party lists, ratings, opposition, and relations have mouse-wheel scrolling.
- Party-set IDs in news are displayed as localized party names.
- The Voting item is hidden from the creative inventory; registry entries and existing placed legacy blocks are retained.
- Supplied logo is installed as `electionsmodlogo.png` and referenced from `mods.toml`.

## Checks performed
- `CalendarRateMathTest` compiled and passed with Java 17.
- `ParliamentColorsTest` compiled and passed with Java 17.
- All seven locale JSON files parsed successfully and now contain the same 607 translation keys.
- Complete ForgeGradle build is not confirmed. Downloading Gradle 8.8 failed because `services.gradle.org` was unreachable from the current environment.

## Not included yet
- Replacement flag pack: awaiting the user-provided archive.
- 85/15 politician gender distribution and moustache frequency.
- Smaller Publicity window and New Life model.
- Region-grouped nation selection.
- Updated character information card.
- Dynamic party formation.
