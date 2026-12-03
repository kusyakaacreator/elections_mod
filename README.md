# DiplomateCraft: Elections

Minecraft Java Edition 1.20.1 / Forge 47.2.0. Mod ID: `elections_mod`; project version: `0.1.0`.

## Build

Use Java 17 and run:

```sh
./gradlew build
```

The distributable jar is written to `build/libs/`. ForgeGradle downloads Minecraft and Forge artifacts on the first build.

## Current gameplay

On a player's first join, the character and nation setup appears. The saved player profile includes the nation, gender, name, ideology, and party. The overworld calendar starts at 01.01.2000 and is saved as world data. Use the Time Speed Controller to choose x1, x2, or x3. Place a Voting Booth and interact with it to start a three-minute election; the poll and date are synchronized to clients. A failed first round advances to a top-two runoff on the next simulated day, and a decisive winner schedules the next election four years later.

Interface, ideology, party, and system strings have Russian and English language resources. Candidate names use the nation-specific lists. The item and booth use cuboid JSON models; UI transitions are rendered in the client screens.
