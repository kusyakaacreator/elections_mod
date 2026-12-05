# elections_mod 0.6.4 — consolidated implementation status

## Implemented in the source tree

### Executive and parliamentary timeline
- A runoff is scheduled seven in-game days after the first executive-election round when no candidate wins outright.
- The elected president / prime minister is inaugurated one in-game calendar month after the final executive-election result.
- Parliamentary elections are scheduled five in-game calendar months after inauguration.
- The pending runoff, inauguration date and elected-official snapshot are stored in world `SavedData` and restored after save/reload.

### Interface and campaign publicity
- The player's identity HUD is compact and anchored to the upper-left corner; date and next-election information remain at the upper-right.
- Publicity ideas use a two-column, paginated layout. Selecting an idea only stages the selection; `Next` only changes the page; `Done` submits the selected idea. The footer is separated from the choice grid.
- Parliamentary election rows are text-based; leader portraits are omitted so vote shares and seat counts remain visible.

### Political directory and opposition
- The Parties item includes the My Party tab, with previous executive / parliamentary results, current support and rating, year-on-year changes, seat count and government/opposition status.
- The Relations tab filters out the player's own party.
- Opposition and coalition actions have separate target selectors. The chosen target is applied explicitly and validated server-side.

### Character profiles and election participation
- Character creation stores a selected day and month of birth; birthday calculations handle February 29 and older profiles are migrated from the legacy next-birthday date.
- A player who did not participate in the most recently completed executive election receives a one-time chat notice with the winner and result on next login.

### Nations, names and portraits
- Fourteen requested countries are selectable: Ecuador, Honduras, Tunisia, Algeria, Nicaragua, Belize, Costa Rica, El Salvador, South Korea, Philippines, Papua New Guinea, Barbados, Dominica, and Trinidad and Tobago.
- Nation election presets, ideology lists, name pools and flag resources cover the expanded selectable nation list.
- The Caucasus portrait pool includes the newly supplied images and a mixed set of Caucasus / white male portraits for Georgia, Armenia, Azerbaijan and selected Russian profiles. Spain and Portugal also have a small expanded light-skinned male pool.
- The portrait resource directory currently contains 119 PNG files; the flags directory contains 95 PNG files.

### Regional referendums
- The 11 requested historical scenarios are represented in `ReferendumEventData`: Dagestan (Russia, 2007), Yakutia (Russia, 2008), Bashkortostan (Russia, 2011), Bougainville (Papua New Guinea, 2009), Palestine (Israel, 2012), Wales (UK, March 2014), Scotland (UK, July 2014), Northern Ireland (UK, November 2014), Texas (USA, 2014), Quebec (Canada, 2016), and Ruthenia (Ukraine, 2008).
- Each requested scenario uses an independent 1-in-100 roll. The country-roll marker and pending event queue are persisted in world data, so adding another multiplayer player does not replace already scheduled events.
- The simulated electorate uses separate local-resident and other-citizen support values. Eligible players from the host nation can support unity, support independence, or abstain; their choices adjust the corresponding simulated side.
- Resolved independence status is saved and included in the political/news state.

### Multiplayer news
- When more than one nation is represented by complete player profiles in a world, players receive generated, country-tagged international headlines about simulated election results, laws and major world events from the other represented nations.
- News is shared across the server and displayed as domestic or foreign according to the viewing player's nation.

## Validation status

- The seven locale JSON files (`ru_ru`, `en_us`, `fr_fr`, `de_de`, `es_es`, `it_it`, `pl_pl`) parse successfully and each contains 718 keys.
- The portrait and flag resource sets contain 119 and 95 PNG files respectively; resource references and atlas dimensions have targeted tests.
- Targeted pure-Java tests cover election timing, seat allocation, nation profiles, regional referendums, birthday dates, portrait selection, publicity data and political data.
- **Not yet verified:** a complete ForgeGradle `build` and in-game client/server smoke test. The current execution environment cannot resolve `services.gradle.org`, so Gradle 8.8 cannot be downloaded here. Run `./gradlew clean check build` in GitHub Actions or another Java 17 environment with access to Forge Maven and the Gradle distribution.

## Simulation boundaries

- International headlines are fictional in-game generated events for nations represented by player profiles. They are not real-world news and do not constitute a full autonomous foreign-government simulation.
- Referendum electorates are simulated support shares, not individual census-sized NPC voter populations.
- A successful referendum records the region's independence in world data and political news. This mod has no geographic province ownership layer, so it does not detach terrain or create a fully independent nation-state map.
- Where the request specified only early / middle / late within a year, the event uses a representative month-level date documented in `ReferendumEventData`.
