# DiplomateCraft: Elections

Minecraft Java Edition 1.20.1 / Forge 47.2.0. Mod ID: `elections_mod`; project version: `0.3.2`.

## Build

Use Java 17 and run:

```sh
./gradlew build
```

The distributable jar is written to `build/libs/`. ForgeGradle downloads Minecraft and Forge artifacts on the first build.

## Current gameplay

On a player's first join to a world, the character and nation setup appears. The profile is saved in that world's data, and returning to the same world does not show setup again. The New Life item opens the character creator again without the start screen and resets the previous election result. The overworld calendar starts at 01.01.2000 and is saved as world data. At x1, one calendar day takes one real minute; x2 advances three days per minute, and x3 advances six days per minute. Use the Time Speed Controller to select the multiplier. Elections can be started by interacting with the Voting block. At the scheduled date, a 10-second participation prompt appears; if missed, the next election is rescheduled four years later. Polling rises gradually from 0% over the three-minute election, preventing candidates from winning on the first update. The election ends when a candidate reaches 45%; if nobody does, a top-two runoff starts on the next simulated day.

Interface, ideology, party, and system strings have Russian, English, and French language resources. Candidate names use nation- and gender-specific lists for Russia, the United States, and France. The item and booth use cuboid JSON models; UI transitions are rendered in the client screens.
