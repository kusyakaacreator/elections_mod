# elections_mod update plan

The update is split into reviewable stages. Each stage should be tested before the next one is merged.

## Stage 1 — election and calendar foundations

**Implemented in this archive:**
- Candidate participants cannot cast a voter ballot in the same election or its runoff.
- The server chooses and stores the PR proposal; the client receives that exact proposal and the server validates the response.
- PR has Accept and Decline actions; declining leaves rating unchanged.
- PR proposal queue is capped at one pending offer and is deduplicated across repeated ticks/reconnects.
- 50 PR proposal variants are available in Russian, English, and French.
- Time controller has pause and x1–x5. x1 is one in-game calendar day per real minute; x5 is five days per real minute.
- Pause also freezes election invitation and election countdown timers.
- Existing world saves retain their speed value; the new speed range is persisted.

## Stage 2 — parties and political roster

**Implemented in this archive (Forge compile still pending):**
- Persistent party records with ideology, rating, leader, deputy, two succession candidates, relation, and opposition target.
- A roster of eight parties (player party plus seven generated rivals), saved to world data.
- New life generates a fresh political generation; relaunching the same world retains it.
- Added the Parties item and five tabs: Parties, Party Leaders, Opponent Ratings, Opposition, and Attitude Toward Us.
- Rival party leaders are also used by the existing candidate generator.

## Stage 3 — opposition, alliances, and news

**Implemented in this archive (Forge compile still pending):**
- Player can toggle their party's opposition status against the current ruling party; the server blocks a ruling party from opposing itself.
- Player can propose an alliance with another party. Acceptance chance is influenced by that party's relation toward the player's party; accepted coalitions merge existing groups.
- Player can leave a coalition; opposition status is tracked separately from coalition membership.
- News tab added as the sixth section in the Parties item. It shows recent events from politics and public life.
- World and political news are generated on simulated calendar days, localized in Russian, English, and French, and saved with the world (40 most recent items).
- Party ratings can shift from generated events; the ruling party's rating is synchronized with the player profile when the player holds office.
- Political actions are validated server-side and the directory is refreshed for connected clients.

## Stage 4 — presidential and parliamentary election systems

**Implemented in this archive (full Forge compile and in-game test still pending):**
- Player and AI candidate support are materially affected by approval / party rating.
- Optional election-result challenge after a landslide second-round defeat, with 0.2% success probability.
- Parliamentary election starts one in-game month after the presidential / prime-minister election.
- The party that won the national election receives a 22% parliamentary election weight advantage.
- Parliament size can be set from 120 to 350 seats in the start menu and persists in world data.
- Seats are allocated proportionally with the largest-remainder method.
- Added a parliamentary election screen based on the supplied reference, with party leaders and percentages on each side and the seats in the centre.


## Stage 5 — nations, names, parties, and languages

**Prepared in this archive (full Forge compile still pending):**
- Added 37 selectable nation entries in the requested order, including language-group variants for Switzerland, Belgium, and Luxembourg.
- Added the ordered nation-selection screen; the client sends the selected enum to the server using an expanded network field.
- Added regional first-name pools with 30 male and 30 female entries per regular culture group; the Baltic States have 10 for each gender. Family-name pools are included for every group; Baltic, Polish, Czech/Slovak, Bulgarian, and Russian surnames use gender-specific forms.
- Added 50 localized party-name endings in all seven locale resources, combined with ideology prefixes for a large variety of party names.
- Added German, Spanish, Italian, and Polish locale files. Core nation/creator/ideology/party strings are localized; some legacy event and screen strings still use English fallback and are scheduled for the final localization pass.

## Stage 6 — portrait integration and localization pass

**Prepared in this archive (full Forge build and in-game test still pending):**
- Imported all 52 supplied portrait images, normalized them to 210×210 RGBA textures, and mapped them to gender, available age group, and applicable country-specific pools.
- Added player portrait selection and server-side validation. AI leaders, deputies, successors, election candidates, parliamentary results, and the player HUD/screens now carry portrait IDs.
- Added migration for saved profiles, party leaders, and candidates without valid portraits.
- Completed the German, Spanish, Italian, and Polish legacy UI/news/PR translations; all seven locale JSON files have the same 386 keys.
- Added and passed `PortraitDataTest`; the existing political-data, vote-math, and parliament-math standalone tests also pass.
- Validated all 52 portrait resources and locale JSON files.

## Final release verification (remaining)

- Run the full Gradle/Forge 1.20.1 build with Java 17 and Gradle 8.8 in an environment that can download or already has ForgeGradle/Minecraft dependencies.
- Launch a client and server, test profile creation and old-save migration, and smoke-test elections, parliament, political directory, portraits, time controls, and all seven locales.
- Fix any compile/runtime issues found, then produce the release JAR.

## Current build limitation

This environment could not download the configured Gradle 8.8 distribution (`services.gradle.org` is unreachable). Source syntax and localization files can be inspected here, but a full Forge compile and in-game test still need to be run in a Java 17 environment with Gradle 8.8 and Forge 1.20.1 dependencies available.
