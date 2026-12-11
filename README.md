# elections_mod

Minecraft Java Edition 1.20.1 / Forge 47.2.0. Mod ID: `elections_mod`; project version: `0.7.5` (source update).

## Update 0.7.5 — regional country sorting, national name pools and publicity availability

- Restored the continent/region tabs in the nation picker at the existing left-side position: All, Europe, Asia, Africa, Middle East, Caribbean, Central America, South America, North America, Oceania and Autonomies (shown when available).
- Countries inside every tab are sorted A–Я using the translated country name and the active Minecraft language's collation rules. The tabs stay in their existing column; this does not flatten the country list or move the selector layout.
- Belarusian and Ukrainian names/surnames now use dedicated national base pools rather than inheriting Russia's full base lists. Added extra local given names and surnames so the pools remain large after removing Russian inheritance.
- Russian Cyrillic supplemental names/surnames from the shared Eastern-European set are now exclusive to Russia. Poland, Hungary, Romania, Moldova, Ukraine and Belarus retain their own country-specific name pools; Central-European and U.S. supplemental pools remain separate.
- Ordinary daily publicity is now usable during an active election as well as outside the campaign window. Its own 60-day cooldown still applies. Election promises and campaign actions keep their election-window rules, while public initiatives retain their independent 120-day cooldown.
- Save schema and network packet format are unchanged; the update only changes selection, generation and publicity availability rules.

### 0.7.5 validation boundary

The data package compiled with Java 21. `PoliticalDataTest` passed, including country-pool size/uniqueness and checks that Russia-only supplemental names do not leak into neighbouring European pools. A pure-Java smoke test confirmed that the ten regional tabs partition all 102 selectable nations (post-Yugoslavia split) without duplicates and that daily publicity availability follows its own cooldown while the election window is active. All seven locale files parse and have identical key sets. The full ForgeGradle/JUnit build remains unverified because `services.gradle.org` cannot be resolved from this environment; no JAR is included.

## Update 0.7.4 — election balance, names and publicity windows

- Removed the translucent separator stripe from the executive-election candidate list, made its panel opaque, and removed the compact party-colour swatches/side markers from the parliamentary screen. The chamber seat markers are neutral grey, without party-colour squares.
- Added 30 surnames for each of the Eastern European, Central European and U.S. supplemental pools, 15 male and 15 female first names per group, and ten additional common Russian surnames including Медведев.
- Candidate incident/death events are rolled once per executive election at 1.5% overall, not once per candidate; the chance therefore does not grow with ballot size.
- First-election candidate appeal is less dominated by the current ruling party's rating. Personal appeal and campaign variation can allow a challenger to start ahead.
- Party ratings now receive a monthly political-mood change. The ruling party has additional governing-fatigue risk but may also gain from successful reforms; all parties remain within 0–100 and player-party values are synced to the owner's profile.
- The nation picker now lists all available countries alphabetically by their translated display names.
- Campaign promises unlock 60 days before the next executive or parliamentary election and remain available during the election. Public initiatives have an independent 120 in-game-day cooldown. Daily publicity and campaign actions keep their separate cooldowns.
- If no player registers during the 10-second window, the NPC ballot starts anyway. Players in that nation can follow the live election, vote as citizens, and see the result without being candidates.
- Debate support labels now use first-initial + surname format (for example, М.Николенко).
- Network protocol version increased to 23 for the expanded publicity-menu packet. The saved calendar schema remains version 23 because no new calendar-level fields were introduced.

### 0.7.4 validation boundary

The data package and pure-Java election, publicity and rating helpers compile with Java 21. A smoke harness confirmed 35 supplemental first names per gender for Russia, Germany and the U.S., 1.482% observed candidate-incident rate over 200,000 deterministic trials, the 60-day promise window, and the 120-day initiative cooldown. All seven locale files parse and contain the same 1,018 keys. The full ForgeGradle build and JUnit suite could not run because `services.gradle.org` cannot be resolved from this environment.

**Separate regional-map add-on boundary:** U.S. state-level partisan colouring, removing neutral map regions, and expanding U.S. city markers belong to `kusyakaacreator/elections_regional_ADDON`, not this base-mod repository. The add-on currently contains 102 U.S. city points across 56 regions, with five U.S. territories lacking city points; those map-data changes are not included in this 0.7.4 base-mod archive.

## Update 0.7.3 — debate flow, political diversity and daily publicity

- Character-creator value fields are ordinary, hoverable grey buttons matching the arrow controls. Clicking a displayed name, surname, date, ideology, portrait or party colour does nothing; only the arrows change those selections. Party-colour arrows remain beside the value and the preview swatch follows the selected colour.
- Reworked debates into a single-opponent format lasting exactly three minutes: three rounds of one minute each. Each round contains two different opponent questions. For each question, the player selects an answer and then asks a counter-question; the opponent's rebuttal varies with the quality of the player's answer/question. The second question has its own answer and counter-question choices rather than repeating the first set.
- Every answer and counter-question can move audience support. The debate screen shows both participants' initials and support percentages at the upper left and a live two-line support graph at the upper right. Evasive answers or an evasive opponent reply close that topic for the rest of the round; unanswered turns also close the topic.
- Escape closes the debate window without declining or cancelling the event. The active debate remains saved and can be reopened from the Parties item. The invitation text distinguishes a player-issued challenge from an invitation received from an opponent; only the initiator and the selected opponent are shown in the debate.
- Added two daily-publicity sections: campaign promises and public initiatives, each with 12 selectable actions. They use the existing server-side daily publicity cooldown and update political approval/news through the normal publicity handler.
- NPC names are generated independently of the player's chosen name/surname. Country name pools remain regional; Russian NPC pools filter minority-specific Caucasus/Jewish entries from the ordinary pool and only draw them through rare branches. NPC ideology selection balances broad political families instead of copying the player's ideology.
- In larger election fields, low-appeal parties with a non-zero appeal retain approximately 2–5% of simulated votes instead of disappearing. Candidate party-colour squares use one fixed vertical marker column across the election rows.
- All seven locale files contain 1,016 matching keys, including the distinct second-question answer/counter-question text and the new publicity sections. Calendar save schema remains version 23; no additional persistent schema fields were introduced.

### 0.7.3 validation boundary

Executable data checks passed for political names and nation election presets, portrait resource coverage, parliament colours, and a pure-Java smoke harness for the three-minute debate timing, vote-share floor, and publicity catalog indices. Java delimiter checks and locale JSON/key-set checks also passed. A full ForgeGradle build, JUnit suite and in-game test remain unverified because the Gradle 8.8 distribution host (`services.gradle.org`) could not be resolved in this environment. No `.jar` is included.

## Update 0.7.2 — election start choices and portrait controls

- The third game-setup screen offers immediate or delayed first elections. Immediate mode registers the player and opens a 10-second registration window. Delayed mode announces the initial 2000 incumbent/result and schedules the next executive election using the country's leadership term.
- Added Standard calendar speed at 0.9 simulated days per real second.
- Character creation received selectors for name, surname, ideology, portrait, birthday day/month and party colour, plus a head-only player-skin portrait option.
- The initial debate timing/flow from 0.7.2 was corrected in 0.7.3: debates now last three minutes total, use one opponent, and contain two question-and-counter-question exchanges per round.
- Save schema is version 23; older calendar progress values are migrated.

### 0.7.2 validation boundary

Pure-Java rate/debate smoke tests and locale JSON parsing pass. All seven locale files contain 904 matching keys. Full ForgeGradle/JUnit and in-game testing are unverified because Gradle 8.8 could not resolve `services.gradle.org` in this environment. No `.jar` is included.

### Requests reserved for a follow-up stage

Mayoral elections, election promises and regional mobilization, election-result appeals/protests, full coalition joint candidate slates and naming consent, post-victory coalition negotiations, internal party leadership succession/second-term choices, simultaneous player-vs-player debate turns, and trimming the separate U.S. regional city marker catalogue are not complete in this update.

## Update 0.7.0 — election pacing, debate events, international news and political identity

- Executive and parliamentary polling begins at 0 and builds progressively over the full election window. Candidate appeal changes only slightly around its baseline; parliamentary support uses a stable party-rating baseline with bounded noise rather than a cumulative random walk. Displayed vote totals are reduced to a 10,000-vote scale.
- Executive election rounds, including U.S. two-camp ballots and runoffs, now use the full timer. A runoff resets candidate vote totals and support to zero before it begins.
- Scheduled candidate registration is kept open while its registration timer is active; calendar-day advancement is paused during registration so the window cannot be skipped by a fast calendar.
- The generated starting government now has an incumbent leader from the ruling party, persisted as the initial president and announced in the political news feed.
- Added political debates: invitations are issued no more than once every two in-game years; each debate lasts two real minutes and has four timed rounds. Answers affect the score, a win gives +5 political points, a loss gives −5, and declining has no rating penalty. The timer pauses while the player is offline.
- Added richer domestic and international news. International briefs are generated from a rotating pool weighted toward major countries and are tagged as foreign coverage in the news feed.
- Russian NPC name generation excludes the special North-Caucasus name pool from its ordinary pool; those names are only selected through a rare 2% branch. Russian male NPC portrait generation uses the same rare 2% Caucasus branch rather than mixing those portraits into the ordinary Russian pool.
- AI portrait selection is shuffled in the character creator, with dedicated Ukraine, Russia, Belarus and Israel portrait variants moved to the end of the cycle. Roster generation avoids repeating portraits while unused eligible faces remain.
- Starting a new life requires confirming the parliamentary chamber size again. Party colours are persistent and locked to the party; the player can cycle to a colour not used by another party. U.S. NPC party labels use the requested Democratic/Republican Party of America names, while custom player party names remain available. Added the Ukrainian surname «Шелемаха».

### 0.7.0 validation boundary

Standalone Java checks for political data and portrait pools pass, including portrait resource coverage, unique roster portraits, the rare Russian Caucasus pool, and the new Ukrainian surname. Locale JSON files parse and share the same key set. A full ForgeGradle build and in-game test remain unverified because the Gradle 8.8 distribution host (`services.gradle.org`) could not be resolved in this environment.

## Update 0.6.6 — respawn settings, NPC/AI controls, names and post-war politics

- Ordinary Minecraft death now restores the complete player profile and the character's settings from the country-scoped saved data. Deaths that end a life through old age, illness, injury, or political assassination carry an explicit retirement/special-death marker and intentionally open the new-life flow without restoring the old profile.
- The New Life character creator now has separate country-level controls for NPC parties/candidates and AI-generated vote shares. Disabling NPCs removes generated NPC parties and leaders from that country's active political directory and stops further NPC party formation and NPC candidacies; player-owned parties and player candidates remain. Disabling AI votes uses only actual human ballots and does not manufacture support when no one votes.
- US executive elections use a two-camp ballot: at most one Democratic candidate and one Republican candidate. A real player can occupy either camp; when NPCs are enabled, a bot fills an unoccupied camp. With NPCs disabled, only registered human candidates appear.
- Added 20 distinct male given names, 20 distinct female given names, and 20 surnames to the requested 16 national pools: Russia, Belarus, Ukraine, Poland, USA, France, Germany, Italy, Spain, Portugal, Brazil, Israel, Serbia, Romania, Hungary and Canada. Russian profiles also have a separate North-Caucasus name/surname pool. Russian, Belarusian, Ukrainian and Polish profiles can rarely draw three additional male and three female Jewish given names plus eight related surnames.
- Added Botswana, South Africa, Tanzania, Nigeria, Ethiopia, Guinea, Zambia, Benin, Niger, Chad, Gambia and Namibia. Each has 15 male given names, 15 female given names and at least 30 family names. The seven locale files include the new country labels and settings; all seven currently contain 761 keys.
- Imported all 73 images from `skins5.zip` and all 18 additional images from `skins6.zip`. The latter adds seven female 30–50 portraits, eight male 30–50 portraits, and three male 50–70 portraits; all are normalized to 210×210 RGBA and integrated into the age-appropriate pools. Dedicated Arab, Asian, African and Latin-American portrait pools remain separate; Brazil and the Spanish/Portuguese pools also receive the new mixed male set. The five dedicated post-war portraits remain reserved for generated post-war NPCs and are excluded from player selection.
- Removed flag icons from the country-selection and character-creation screens. The old bitmap flag atlas remains removed; the country picker is text-only.
- Montenegro's referendum in Yugoslavia is mandatory on 21 May 2006. The other previously requested historical referendum events retain their individual 1% roll.
- European post-war political movements use hidden `postwar_*` ideologies and a separate five-portrait pool. The weighted selection is 75% nationalism/populism/conservatism, 20% rare militarism/revanchism/centrism/right-populism, and 5% very-rare left-populism/social-democracy/communism. These ideologies are not available in character creation. A movement forms 600 days before the next executive election after an eligible country has a recorded non-occupied war outcome, and only when NPCs are enabled.

### 0.6.6 simulation boundary

The existing project contains a built-in Macedonian war event, which now calls the post-war outcome hook. The generic `WorldCalendar.recordWarOutcome(occupied, server)` API is ready for other war-resolution events, but the project does not yet model wars for every European country. Therefore post-war parties are automatically triggered only by war scenarios that actually call this method; the feature does not invent wars or infer occupation for countries without a war event.

### 0.6.6 validation boundary

Java 17 compilation and executable smoke tests for the standalone political data, nation presets, portrait pools, African and supplemental name counts, Jewish and Russian mountain name pools, AI-vote math, US camp rules, and post-war ideology distribution passed. The 91 portraits imported from `skins5.zip` and `skins6.zip` are present at 210×210; the portrait directory now contains 210 PNG files in total, and all seven locale JSON files parse and contain the same 761 keys. A full ForgeGradle build and in-game multiplayer/respawn test remain unverified because Gradle 8.8 could not be downloaded in this environment (`services.gradle.org` DNS resolution failed).

## Supplement to 0.6.5 — country calendar boundary and individual flags

- The country's SavedData key is now explicit and validated in the save. Finland and Barbados, for example, resolve to different keys; players on the same country intentionally share one national election. A mismatched saved country namespace is rejected rather than inheriting another country's completed-election flag.
- The persistent calendar index is validated against selectable nation IDs, and each country calendar is ticked only while a player from that country is online.
- Removed the small `nation_flags` bitmap atlas (its JSON provider and both PNG copies). Every nation-selection and character-creation flag now resolves directly to its own `textures/gui/flags/<nation_id>.png` image. The multiplayer tab list displays the translated country name instead of the pixelated bitmap glyph.

## Update 0.6.5 — multiplayer country isolation

- Each selectable nation has its own saved political calendar, party registry, leaders, candidates, polling, parliamentary cycle, opposition, coalitions, and domestic news. A country calendar only advances while a player from that country is online, so another country's players cannot trigger its executive or parliamentary elections.
- Each player-owned party has a separate owner UUID and a unique party ID, including when two players choose the same generated party token. Every player's party remains in the country's Parties directory and participates in parliamentary party results; presidential candidates are the players who register for the executive election.
- Candidate registration, voting, political actions, publicity, and party-directory synchronization are checked against the player's country calendar on the server.
- The New Life creator includes a third-stage NPC choice: keep NPC parties or disable them. The setting is saved per country and shared by players in that country's political simulation.
- Foreign player election results (wins and losses) are copied into the news journal of other countries represented in the same multiplayer world. Foreign party congresses, statements, and domestic political events are not copied as international news.
- The Elections menu includes a watch-other-country-elections list with per-player status. An active foreign election can be viewed read-only; voting and candidate registration remain disabled while spectating.
- Changing a player's country removes that player's party and candidate history from the previous country's registry. When the last active player leaves a country, its political life is reset so a later new life begins with a fresh party roster. The player's government-system choice remains in their own profile and determines their personal office label.
- The calendar migration and test suite were updated for independent country saves and the persisted schedule. The x5 time-rate option is now truly applied by the day-progress arithmetic rather than being silently clamped to x3.

## Version history

The mod version sequence started at `0.1.0`; the current source update is `0.7.3` (development). The Gradle archive version and generated mod metadata use this value.

## Build

Use Java 17 and run:

```sh
./gradlew build
```

The distributable jar is written to `build/libs/`. ForgeGradle downloads Minecraft and Forge artifacts on the first build.

## Current gameplay

On a player's first join to a world, character setup appears. Profiles and the world calendar are saved. The New Life item opens the creator again. The calendar begins on 01.01.2000; the time controller supports pause and x1–x5 (x1 advances one calendar day per real second, x5 five days per second. Calendar updates run once per server tick with a duplicate-tick guard).

Use the Elections item to open the election selector. The legacy Voting block and its registry entries are retained for existing worlds, but the Voting item is no longer shown in the creative inventory. At a scheduled date, candidate registration opens for one real minute; the calendar date is held during that window so a fast time setting cannot skip it. If nobody registers, the next election is rescheduled. When registration ends, the executive election begins and runs for its full three-minute timer. During each round, click a candidate in the election screen to vote once; reopen the screen using the Elections item while the parliamentary election is active. Completed parliamentary election screens stay locked until the next scheduled parliamentary election; historical results remain available from the Parties directory. A vote adds up to two percentage points, capped at 100%, with other shares reduced if necessary. Presidential and parliamentary support starts at 0% and builds throughout the election timer. Neither the first executive round nor the runoff can finish early; each uses its full three-minute timer. Voters may cast one ballot in each round.

Thirty days before the scheduled election, players can select five campaign promises to improve their candidate's appeal. Publicity is handled by the separate Publicity item and its daily cooldown rules. Use the Rating item to view approval. Characters age each year and leave politics between ages 68 and 77, after which the player creates a new character. Candidate incidents are rare, with a 0.5% chance per candidate at the start of each round.

Interface, ideology, party, and system strings have Russian, English, French, German, Spanish, Italian, and Polish language resources. Character names use nation- and gender-specific lists across 101 selectable nation entries before the historical Yugoslavia split, and 102 after Serbia and Montenegro become separate entries. This includes the expanded 0.6.4 country pool. The player can choose a portrait during character creation; AI leaders and candidates receive an eligible portrait from the supplied portrait set.

## Political directory and news (Stages 2–4)

The **Parties** item opens a server-synchronized political directory with tabs for parties and ideologies, leaders/deputies/successors, opponent ratings, opposition activity, relations toward the player's party, and election results. Players can join or leave opposition, propose coalitions with other parties, and leave coalitions. Other parties may accept or reject proposals based partly on their relations. The separate **News** item contains political news and world events; the latest 200 entries are saved with the world. The roster and news persist across ordinary relaunches; starting a new life generates a new political roster.

## Parliamentary elections (Stage 4)

After a presidential / prime-minister election, the elected official is inaugurated one in-game month later. The parliamentary election is then scheduled five in-game months after the inauguration (six months after the executive election). If the first executive round has no winner, the runoff is held one in-game week after the first round. The party that won the national election receives a 35% support-weight advantage in version 0.5.1 (previously 22%). Party ratings also affect parliamentary vote shares. The chamber size can be entered in the start menu from 40 to 650 seats (default 180); seats are distributed proportionally using the largest-remainder method. During the election, the screen displays party leaders as text, vote percentages, integer seat counts and a seat diagram in the centre; leader portraits are omitted to keep the data readable.

A player who loses the second round by a landslide (36% or less against a winner with at least 42%) can optionally challenge the result. A successful challenge has a 0.2% chance; declining has no penalty.

The 0.6.4 source includes standalone schedule, portrait-pool, nation-profile, and referendum regression tests. For the 0.6.5 multiplayer rules, international syndication is intentionally narrower: foreign countries receive wins/losses for player elections only; domestic party congresses and other routine political events stay in their country of origin. A complete Forge build and in-game test remain pending until CI can run with Gradle 8.8 and the Forge 47.2.0 dependencies.


## Expanded nations and languages (Stage 5)

Character creation now cycles through an expanded nation list: Russia, United States, France, Belarus, Ukraine, Australia, Canada, New Zealand, United Kingdom, Germany, Spain, Italy, Poland, French- and German-speaking Switzerland, French- and German-speaking Belgium, French- and German-speaking Luxembourg, Austria, Hungary, Romania, Moldova, Czechia, Slovakia, Serbia, Croatia, Bosnia and Herzegovina, Georgia, Armenia, Türkiye, Greece, Bulgaria, Azerbaijan, Albania, the Netherlands, and the Baltic States.

New German, Spanish, Italian, and Polish locale files are included. Countries that were requested to reuse a language family share that regional name pool (for example Belarus and Ukraine use the Russian pool; English-speaking countries use the English pool; the French-/German-speaking regional entries use their respective pools). Regional datasets include gender-specific first-name lists and family-name pools; the Baltic States set uses 10 male and 10 female given names plus 10 gendered surnames for each. Party name tokens now support 50 localized endings, providing at least 50 name variants per country and ideology.

Older saves remain compatible: existing nation IDs are unchanged, while newly added nation IDs are persisted as enum names. The setup packet's nation field was widened to support the longer country identifiers.


## Portraits and final localization pass (Stage 6)

The original portrait pack is included under `textures/gui/portraits/` and normalized to 210×210 RGBA textures. The 0.6.4 update adds 13 Caucasus portraits from the newly supplied pack, with mixed Caucasus and white male pools for Georgia, Armenia, Azerbaijan, and selected Russian profiles. The character creator lets the player cycle through portraits that match gender, available age group, and the supported country-specific portrait pools. The selected portrait is validated on the server and synchronized to election screens, parliament results, the political directory, and the player HUD. Existing saves are migrated by assigning an eligible portrait when one is missing.

The portrait selector label and legacy UI, news, and publicity text have been localized across the seven locale files. Each file contains the same 866 translation keys, including the 0.7.2 gameplay messages. A small number of identical spellings are intentional country names and international loanwords.

`PortraitDataTest`, `PoliticalDataTest`, `VoteMathTest`, and `ParliamentMathTest` pass when compiled with the JDK. All 210 portrait textures, all 95 flag textures, and all locale JSON files were validated. The complete Forge build and in-game smoke test remain pending because Gradle 8.8 cannot be downloaded in the current environment.


## Update 0.5.1 notes

Version 0.5.1 adds 25 selectable nations (including Latvia, Lithuania and Estonia instead of a single Baltic States entry), flag textures, regional name pools, requested Arab and Israeli ideology pools, and Arab/Asian portrait pools from the supplied `skins2.zip`. Commander portrait image files are preserved but excluded from ordinary politician and election-candidate pools. The portrait selector now shows numbered variants. The US government-system selector is hidden, and the calendar advances from the server tick event instead of a per-level tick event. After an election, the Voting block remains locked until the next scheduled election. Parliamentary result rows show vote share and integer seat counts.

Some larger systems requested for a future update are not part of 0.5.1: three-year internal party leadership elections and their cancellation rules; player-appointed deputies and successors with a 150-day cooldown and dismissal controls; a separate US Congress election cycle; and Israel's full separate parliamentary system with named Arab party organizations. See `UPDATE_0.5.1_SCOPE.md` for the exact implementation boundary.


## Update 0.5.2

- German (`de_de`) and Spanish (`es_es`) locale files are retained and extended. They were already present in the supplied 0.5.1 source; 0.5.2 adds the new event, referendum, Macedonian party and Yugoslavia strings to all seven locales.
- The time controller, ballot, rating and voting-booth block now use new 16×16 pixel-art textures in the same navy / parchment / gold palette as the Parties item.
- Added a Tatar-language pool of ten male given names and ten male surnames for Tatarstan.
- Macedonia's roster always contains the Democratic Party of Albanians (DPA) as an ordinary candidate party. Its support rating is generated from the same normal rating range as other parties; it receives no election-winning bonus. If it loses a completed national election, a conflict news event is scheduled two in-game days later. If it wins, that conflict is not scheduled.
- Eligible host nations receive a one-time 10% roll for their requested independence referendum: Russia / Tatarstan, Spain / Catalonia, Bosnia and Herzegovina / Republika Srpska, United Kingdom / Scotland (all dated 1 June 2005), and Yugoslavia / Montenegro (21 May 2006). A three-day voting window opens; each eligible player can either add five percentage points to the unity side (capped at +20) or abstain. The result is saved and reported in the political news feed.
- Montenegro's successful independence result marks the region independent, switches the remaining player profiles to Serbia, and changes the nation picker from Yugoslavia to separate Serbia and Montenegro entries. Prior 0.5.1 Serbia/Montenegro profiles are migrated to Yugoslavia until that split occurs.
- The mod does not contain a geographic province/map ownership system. Therefore secession is persisted in the world event state and news feed, but it cannot detach a rendered territory from a world map.

## Verification boundary for 0.5.2

JSON locale files, model JSON, item/block texture dimensions, Java 17 compilation of the standalone political data and referendum math, and a targeted pure-Java smoke check are validated. The full JUnit suite, a complete ForgeGradle build, and an in-game test still need to run through GitHub Actions in a Java 17 / Forge 47.2.0 environment with dependencies available.


## Update 0.6.2 — stage 1 (calendar and election core)

- Removed the x5 time-speed option. The controller now offers pause and x1–x4; older saves with x5 are safely migrated to x4.
- The calendar date no longer advances while a parliamentary election is active. The parliamentary election countdown continues, so the vote can finish without the in-game date moving.
- Starting a new life resets the shared political timeline to 01.01.2000, clears the partial-day timer, returns speed to x1, and restores the chamber size to the default 180 seats. The new character's first birthday is recalculated from the reset date.
- The second-round early-finish threshold is now 58% instead of 45%. If the round reaches its timer limit first, the leading candidate still wins.

This is the first stage of 0.6.2, not the complete feature list requested for the update. A full Forge build and in-game test still need to run in GitHub Actions because Gradle 8.8 cannot be downloaded in this environment.


## Update 0.6.3 — Stage 1

Stage 1 updates the calendar to x1 = one in-game day per real second, x2 = two days per second, and x3 = three days per second. Legacy saved calendar progress is migrated to the new 20-server-tick day scale. The old x4/x5 saved speed values are clamped to x3.

Parliamentary election screens are now available only while the election is active; after completion, the Elections menu explains when the next parliamentary election will take place. Historical results remain in the Parties directory. The player party can cycle through an unused chamber color during an active parliamentary election; party colors are saved to world data and NPC party colors are assigned stable palette slots. Time-speed changes are synchronized to all connected clients. The directory lists all current party leaders and retains historical presidential candidates; the Parties, Ratings, Opposition, and Relations tabs support mouse-wheel scrolling.

Party-set identifiers in political news are resolved to localized party names rather than exposing internal file-like identifiers. The legacy Voting item is hidden from the creative inventory (its registry IDs and existing placed blocks remain for save compatibility). The supplied Elections Mod logo is installed in Forge metadata.

Pure-Java calendar-rate, seat-allocation, and chamber-color smoke tests pass; all seven locale JSON files parse successfully and contain the same 607 translation keys. Full ForgeGradle compilation and an in-game multiplayer test remain pending: Gradle 8.8 could not be downloaded in the current environment.


## Update 0.6.4 — consolidated feature set

- The HUD identity panel is compact and pinned to the upper-left corner; the in-game date panel remains in the upper-right.
- Publicity actions are displayed in two columns. Choosing an idea stages it; **Next** changes the page only; **Done** submits the selected idea. The footer is reserved separately from the option grid, including at smaller GUI sizes.
- The player-information directory includes a **My Party** tab with current rating/support, prior executive and parliamentary results, year-over-year changes, current parliamentary seats and government/opposition position. The Relations tab excludes the player's own party.
- The Opposition tab has separate party selectors for the target of the player's opposition and the target coalition partner. A selected opposition target is applied explicitly; the server validates that it is a different existing party.
- Character creation stores a day/month birthday. Legacy profiles migrate from their prior `nextBirthday` value; February 29 is clamped to February 28 in non-leap years.
- If a player was neither a candidate nor a voter in the most recently completed executive election, the winner and result are reported once on that player's next login.
- Fourteen additional selectable countries are included: Ecuador, Honduras, Tunisia, Algeria, Nicaragua, Belize, Costa Rica, El Salvador, South Korea, Philippines, Papua New Guinea, Barbados, Dominica, and Trinidad and Tobago. Nation selection is grouped geographically.
- The new historical referendum scenarios are listed in `ReferendumEventData`: Dagestan (Russia, 2007), Yakutia (Russia, 2008), Bashkortostan (Russia, 2011), Bougainville (Papua New Guinea, 2009), Palestine (Israel, 2012), Wales (UK, March 2014), Texas (USA, June 2014), Scotland (UK, July 2014), Northern Ireland (UK, November 2014), Ruthenia (Ukraine, 2008), and Quebec (Canada, 2016). Each requested scenario uses an independent 1-in-100 roll. The referendum queue and per-country roll markers are persisted so adding another multiplayer profile does not erase already-scheduled events.
- The referendum result combines a local-resident share and a rest-of-country citizen share at equal weight. Players whose profile nation matches the host country can vote once to support unity, support independence, or abstain. A player's choice adjusts the corresponding side of the simulated electorate.
- In the 0.6.4 baseline, multiplayer international headlines were generated for other active player nations. Version 0.6.5 narrows cross-country delivery to player election outcomes (wins and losses); foreign party congresses and routine domestic political events are not forwarded. These are fictional in-game events, not reports of real-world news or a full independent political simulation for every foreign country.
- Caucasus portrait pools are mixed with the supplied white male portraits for Georgia, Armenia, Azerbaijan and Russia; a small white male subset is included in Spain and Portugal. The current portrait resource directory contains 119 PNG files.

### 0.6.4 Stage 2 integration notes

The consolidated 0.6.4 implementation also includes the compact corner HUD, two-column publicity picker with separate page / submit actions, text-only parliamentary party rows, the My Party history tab, own-party exclusion from Relations, explicit opposition and coalition target selectors, day/month birthday selection, and a one-time winner notice for players who missed the executive election. The 14 additional country profiles, queued 1% referendum scenarios, mixed simulated electorates, player influence and generated cross-country multiplayer headlines are documented in `UPDATE_0.6.4_STAGE2.md` and `UPDATE_0.6.4_ROADMAP.md`.

### 0.6.4 simulation boundaries

A successful regional referendum records the region as independent in saved world data and the political/news feed. The mod does not currently include a geographic province-ownership layer, so the vote does not detach terrain or generate a separately simulated independent state's full government. Local residents and other citizens are represented by separate simulated support shares, not by a census-sized list of individual NPC voters. Historical referendum dates are approximate month-level dates where the request specified early/mid/late in a year.

### 0.6.4 validation boundary

The pure-Java data/math tests, date schedule checks, portrait references, resource image validation, and all seven locale JSON files have been checked locally. All seven locale files currently contain the same 718 keys. A full ForgeGradle build and a Minecraft client/server smoke test still need to run in GitHub Actions or another environment with the Java 17 and Forge 47.2.0 dependencies available.


## Update 0.6.5 validation boundary

The current 0.6.5 source keeps separate `WorldCalendar` saved data per nation. Candidate registration, voting, public directory views, parliamentary scheduling, domestic notifications, and campaign actions are checked against that nation's calendar. A player-owned party is keyed by owner UUID so two players selecting the same party name/token do not collapse into one entry. The Elections menu can show active foreign elections in read-only spectator mode. Each player's government-system preference remains in their own profile.

The third New Life setup stage stores the country-level NPC policy (keep or disable NPC parties). When a player moves to another country, their party, candidate history and old election references are removed from the previous country's active political life. If no active players remain in the old country, its political life is reset for the next new life. Foreign news entries are journal-only and cover player election wins/losses; no foreign party-congress notifications are sent.

The calendar-rate arithmetic supports pause and x1–x5; x4/x5 are not silently clamped to x3. Automated checks include the country/nation, portrait, election schedule, parliamentary math, referendum, profile migration and calendar-rate test suites. This source archive has not yet been fully verified by a successful ForgeGradle build or an in-game multiplayer smoke test.
