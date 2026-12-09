# Elections Mod 0.7.2

Minecraft Java Edition 1.20.1 / Forge 47.2.0.

## Implemented in this source update

### Political debates
- Expanded the debate structure to three rounds of three minutes each (nine minutes total).
- Each round contains four opponent questions: opponent 1 asks question 1, opponent 2 asks question 1, opponent 1 asks question 2, opponent 2 asks question 2. After each answer, the player chooses a counter-question.
- Each answer/counter-question changes the audience-support split. The interface shows the player and both opponents' initials/support percentages in the upper-left and a three-line support chart in the upper-right.
- A scoreless/evasive answer or an unanswered timed turn closes the current topic for the rest of that round. The next round opens normally.
- Escape closes the debate screen without declining or resetting the running debate. The player can reopen it from the Parties item; returning from that item restores the Debates tab.
- The winner gains 5 political points; the loser loses 5. The opponent parties' ratings are adjusted in the opposite direction, including player-owned parties when challenged.
- Eight possible debate topics are available; three are selected for a session.

### Election timing and speed
- The third setup window lets the player choose immediate elections or a later start.
- Immediate mode auto-registers the player and opens a 10-second registration period before the first ballot.
- Later mode records and announces the initial 2000 incumbent/result, starts the country-specific executive term clock, and leaves the player time to build political support before the next election.
- Added a Standard time setting at 0.9 simulated days per real second, slightly slower than x1. Existing x1–x5 and pause settings remain available.
- Save migration now uses calendar schema version 23; older day-progress values are migrated to the new 1/200-day progress scale.

### Character-creation and portrait UI
- Name, surname, ideology, portrait, birth day/month and party-colour values are passive labels; only the arrow buttons change them. The random-name buttons remain separate controls.
- Party-colour arrows remain in the creator, with a live colour swatch.
- Player-skin portraits now render only the face and hat layer, not the entire 64x64 skin, in the creator, election lists, party directory, autonomy election cards and player HUD card.

### Preserved 0.7.1 systems
- Third-stage game settings, configurable party count, signature rules, 24-colour party palette, USA two-camp rules, existing coalition relationship/breakup behavior, autonomy election UI, shuffled portrait selection, and previous election-timing fixes remain in the project.
- The Java lambda capture correction (`candidateNation`) and debate-topic NBT default handling are retained.

## Not included in 0.7.2

The following larger requests are not represented as completed in this package and require another implementation stage:
- Mayoral elections based on regional capital control and local party support.
- Twenty election promises with three uses per election, regional voter-mobilization targeting and election-map-addon integration.
- A full challenge/appeal process against election results, third-term protests and opposition rally coordination.
- A single joint candidate slate for coalitions, named-coalition approval/refusal dialogs, and the post-victory coalition-negotiation workflow.
- Leadership succession after repeated candidacies/terms, internal party elections and the player's decision to stand for a second term or appoint a successor.
- A truly simultaneous two-human debate where both players answer from their own clients; player-owned opponent ratings are updated when challenged, but the debate round itself is currently controlled by the initiating player.
- A dedicated pruning pass for U.S. city/region markers. The main repository source set inspected for this update did not expose the U.S. city catalogue used by the regional map addon.

## Validation boundary

- Pure-Java calendar-rate and debate-math smoke tests passed, including 3 x 3-minute timing, 24 alternating turns, the Standard rate and answer scoring.
- All seven locale JSON files parse successfully and contain the same 904 keys.
- Static source checks confirmed the packet fields, saved-data fields, locale keys and head-only skin-render call sites are present.
- A complete ForgeGradle build, JUnit suite and in-game multiplayer/UI verification were not possible in this environment: Gradle Wrapper 8.8 attempted to contact `services.gradle.org`, and DNS resolution failed. No compiled `.jar` is claimed by this package.
