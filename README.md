# elections_mod

Minecraft Java Edition 1.20.1 / Forge 47.2.0. Mod ID: `elections_mod`; project version: `0.5.0` (the version line started at `0.1.0`).

## Version history

The mod version sequence started at `0.1.0`; this update is `0.5.0`. The Gradle archive version and generated mod metadata use this value.

## Build

Use Java 17 and run:

```sh
./gradlew build
```

The distributable jar is written to `build/libs/`. ForgeGradle downloads Minecraft and Forge artifacts on the first build.

## Current gameplay

On a player's first join to a world, character setup appears. Profiles and the world calendar are saved. The New Life item opens the creator again. The calendar begins on 01.01.2000; the time controller supports pause and x1–x5 (x1 advances one calendar day per real minute; x5 advances five days per real minute).

Use the Voting block to register for the election. Nominations remain open for ten seconds, allowing several players to join; the election then starts. At a scheduled date this window opens automatically, and if no one registers the next election is four years later. During each round, click a candidate in the election screen to vote once; reopen the screen using the Voting block. A vote adds up to two percentage points, capped at 100%, with other shares reduced if necessary. Polls start at 0%; a candidate wins at 45%, otherwise the top two advance to a runoff on the next simulated day.

Thirty days before the scheduled election, players can select five campaign promises to improve their candidate's appeal. Twice a year each player receives a publicity choice, which randomly increases or decreases their approval rating. Use the Rating item to view approval. Characters age each year and leave politics between ages 68 and 77, after which the player creates a new character. Candidate incidents are rare, with a 0.5% chance per candidate at the start of each round.

Interface, ideology, party, and system strings have Russian, English, French, German, Spanish, Italian, and Polish language resources. Character names use nation- and gender-specific lists across the 37 selectable nation entries. The player can choose a portrait during character creation; AI leaders and candidates receive an eligible portrait from the supplied portrait set.

## Political directory (Stages 2–3)

The **Parties** item opens a server-synchronized political directory with six sections: parties and ideologies, leaders/deputies/successors, opponent ratings, opposition activity, relations toward the player's party, and a news feed. Players can join or leave opposition, propose coalitions with other parties, and leave coalitions. Other parties may accept or reject proposals based partly on their relations. Political news and world events are generated as the in-game calendar advances; the latest 40 entries are saved with the world. The roster and news persist across ordinary relaunches; starting a new life generates a new political roster.

## Parliamentary elections (Stage 4)

After a presidential / prime-minister election is completed, a parliamentary election is scheduled one in-game month later. The party that won the national election receives a 22% support-weight advantage. Party ratings also affect parliamentary vote shares. The chamber size can be entered in the start menu from 120 to 350 seats (default 180); seats are distributed proportionally using the largest-remainder method. During the election, the screen displays party leaders and vote percentages to the sides and a seat diagram in the centre.

A player who loses the second round by a landslide (36% or less against a winner with at least 42%) can optionally challenge the result. A successful challenge has a 0.2% chance; declining has no penalty.

The Stage 4 source includes a standalone seat-allocation test. A complete Forge build and in-game test remain pending because Gradle 8.8 could not be downloaded in the current environment.


## Expanded nations and languages (Stage 5)

Character creation now cycles through an expanded nation list: Russia, United States, France, Belarus, Ukraine, Australia, Canada, New Zealand, United Kingdom, Germany, Spain, Italy, Poland, French- and German-speaking Switzerland, French- and German-speaking Belgium, French- and German-speaking Luxembourg, Austria, Hungary, Romania, Moldova, Czechia, Slovakia, Serbia, Croatia, Bosnia and Herzegovina, Georgia, Armenia, Türkiye, Greece, Bulgaria, Azerbaijan, Albania, the Netherlands, and the Baltic States.

New German, Spanish, Italian, and Polish locale files are included. Countries that were requested to reuse a language family share that regional name pool (for example Belarus and Ukraine use the Russian pool; English-speaking countries use the English pool; the French-/German-speaking regional entries use their respective pools). Regional datasets include gender-specific first-name lists and family-name pools; the Baltic States set uses 10 male and 10 female given names plus 10 gendered surnames for each. Party name tokens now support 50 localized endings, providing at least 50 name variants per country and ideology.

Older saves remain compatible: existing nation IDs are unchanged, while newly added nation IDs are persisted as enum names. The setup packet's nation field was widened to support the longer country identifiers.


## Portraits and final localization pass (Stage 6)

All 52 images from the supplied portrait pack are included under `textures/gui/portraits/` and normalized to 210×210 RGBA textures. The character creator lets the player cycle through portraits that match gender, available age group, and the supported country-specific portrait pools. The selected portrait is validated on the server and synchronized to election screens, parliament results, the political directory, and the player HUD. Existing saves are migrated by assigning an eligible portrait when one is missing.

The portrait selector label and legacy UI, news, and publicity text have been localized across the seven locale files. Each file contains the same 386 translation keys. A small number of identical spellings are intentional country names and international loanwords.

`PortraitDataTest`, `PoliticalDataTest`, `VoteMathTest`, and `ParliamentMathTest` pass when compiled with the JDK. All 52 portrait textures and all locale JSON files were validated. The complete Forge build and in-game smoke test remain pending because Gradle 8.8 cannot be downloaded in the current environment.
