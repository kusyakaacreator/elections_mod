# elections_mod 0.6.6 — changelog

## Player respawn and life transitions
- Ordinary Minecraft death restores the complete character profile and personal settings from the country-scoped `WorldCalendar`.
- Old-age retirement, illness, injury and political assassination are marked as special life-ending causes; these do not restore the previous life when the player respawns/opens the new-life creator.
- The respawn clone fallback reads from the player's own nation calendar rather than the legacy/default calendar.

## NPC and AI vote controls
- Added a separate New Life creator control for NPC political activity and AI-generated vote shares.
- NPC mode off removes generated bot parties and leaders, suppresses future NPC party formation, and excludes NPCs from election ballots; player-created parties and player candidates are retained.
- AI votes off counts only actual player ballots; if no player votes are cast, the game does not invent a winner from polling shares and reschedules the election.
- These controls are persisted at country level and synchronized to clients.

## United States elections
- The US ballot has two camps only: one Democrat and one Republican.
- A human candidate can occupy a camp, with duplicate registration in the same camp rejected.
- If NPCs are enabled, an NPC fills each unoccupied camp. If NPCs are disabled, only registered human candidates appear.

## Name data
- Added 20 distinct male names, 20 distinct female names and 20 surnames for Russia, Belarus, Ukraine, Poland, USA, France, Germany, Italy, Spain, Portugal, Brazil, Israel, Serbia, Romania, Hungary and Canada.
- Added North-Caucasus male/female first-name pools and surnames for Russian profiles.
- Added three male and three female Jewish given names plus eight surnames for Russia, Belarus, Ukraine and Poland.
- Added Botswana, South Africa, Tanzania, Nigeria, Ethiopia, Guinea, Zambia, Benin, Niger, Chad, Gambia and Namibia. Each pool has 15 male names, 15 female names and at least 30 surnames.

## Portraits and country picker
- Imported all 73 PNGs from `skins5.zip`, normalized to 210×210 RGBA textures.
- Added all 18 portraits from `skins6.zip`: seven women aged 30–50, eight men aged 30–50, and three men aged 50–70. All are normalized to 210×210 RGBA textures and included in the active portrait resource folder.
- New 30–50 portraits are selectable for matching generic adult profiles; new older male portraits are selectable from age 50. The dedicated Arab, Asian, African, and Latin-American portrait pools remain separated. The new male set also expands Brazil's mixed pool and the Spanish/Portuguese mixed pool.
- The clean-shaven preference now includes the visibly clean-shaven additions, preserving the existing 85% clean-shaven draw rule for generated male politicians.
- Five dedicated post-war portraits are excluded from player portrait pools and used only by generated post-war politicians.
- Country selection and character creation no longer show flags. The former pixelated bitmap atlas remains removed.

## Referenda and post-war political movements
- Montenegro's referendum in Yugoslavia is mandatory on 21 May 2006, bypassing the 1% chance roll.
- Other previously requested referendum scenarios remain optional with a per-event 1% chance.
- Eligible European countries with an explicitly recorded non-occupied war outcome can generate one post-war political party and leader 600 days before the next executive election.
- Post-war ideology weights are 75% nationalism/populism/conservatism, 20% militarism/revanchism/centrism/right-populism and 5% left-populism/social-democracy/communism.
- All `postwar_*` ideologies remain hidden from player character creation. The five post-war portraits are likewise excluded from player-selectable portrait lists.

## Validation boundary
- Java 17 standalone compilation passed for political data, name pools, portraits, nation presets, region rules, US camp rules, AI vote math, referendum schedule data and post-war generation data.
- Executable smoke checks passed for 101 selectable nations, 16 supplemental nation pools, all 12 African name pools, Jewish pools, Russian mountain pools, 73 portrait files and post-war weighting. Existing `PoliticalDataTest`, `PortraitDataTest`, `NationElectionDataTest` and `CalendarRateMathTest` main-style checks passed.
- All seven locale JSON files parse and have the same 761 keys.
- Full ForgeGradle compilation, the complete JUnit suite, and in-game respawn/multiplayer testing have not yet been completed: downloading Gradle 8.8 from `services.gradle.org` failed because DNS resolution was unavailable in this environment.

## War simulation limitation
The existing mod has a built-in Macedonian war event, which now calls the post-war hook. `WorldCalendar.recordWarOutcome(occupied, server)` is public for other war-resolution events to call, but the project does not currently simulate wars for every European nation. Post-war politicians are therefore automatically triggered only for war events that actually call this hook.
