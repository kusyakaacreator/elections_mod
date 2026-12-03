# DiplomateCraft: Elections

Minecraft Java Edition 1.20.1 / Forge 47.2.0. Mod ID: `elections_mod`; project version: `0.4.0`.

## Build

Use Java 17 and run:

```sh
./gradlew build
```

The distributable jar is written to `build/libs/`. ForgeGradle downloads Minecraft and Forge artifacts on the first build.

## Current gameplay

On a player's first join to a world, character setup appears. Profiles and the world calendar are saved. The New Life item opens the creator again. The calendar begins on 01.01.2000; x1, x2 and x3 advance one, three and six days per real minute respectively. It pauses while nominations and voting are active.

Use the Voting block to register for the election. Nominations remain open for ten seconds, allowing several players to join; the election then starts. At a scheduled date this window opens automatically, and if no one registers the next election is four years later. During each round, click a candidate in the election screen to vote once; reopen the screen using the Voting block. A vote adds up to two percentage points, capped at 100%, with other shares reduced if necessary. Polls start at 0%; a candidate wins at 45%, otherwise the top two advance to a runoff on the next simulated day.

Thirty days before the scheduled election, players can select five campaign promises to improve their candidate's appeal. Twice a year each player receives a publicity choice, which randomly increases or decreases their approval rating. Use the Rating item to view approval. Characters age each year and leave politics between ages 68 and 77, after which the player creates a new character. Candidate incidents are rare, with a 0.5% chance per candidate at the start of each round.

Interface, ideology, party, and system strings have Russian, English, and French language resources. Candidate names use nation- and gender-specific lists for Russia, the United States, and France. The item and booth use cuboid JSON models; UI transitions are rendered in the client screens.
