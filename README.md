# DiplomateCraft: Elections

Minecraft Java Edition 1.20.1 / Forge 47.2.0. Mod ID: `elections_mod`; project version: `0.1.0`.

## Build

Use Java 17 and run:

```sh
./gradlew build
```

The distributable jar is written to `build/libs/`. ForgeGradle downloads Minecraft and Forge artifacts on the first build.

## Current gameplay

On a player's first join, the character and nation setup appears. The saved player profile includes the nation, gender, name, ideology, and party. The overworld calendar starts at 01.01.2000 and is saved as world data. One calendar day takes one real minute at x1, 30 seconds at x2, or 20 seconds at x3. Use the Time Speed Controller to select the multiplier. Place a Voting Booth and interact with it to start an election; the poll and date are synchronized to clients. The election ends as soon as a candidate reaches 45%; if nobody does, a top-two runoff starts on the next simulated day. The winner schedules the next election four years later.

Interface, ideology, party, and system strings have Russian and English language resources. Candidate names use the nation-specific lists. The item and booth use cuboid JSON models; UI transitions are rendered in the client screens.
