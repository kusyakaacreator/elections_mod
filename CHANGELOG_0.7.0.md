# elections_mod 0.7.0

## Elections and polling

- Candidate and party vote shares start at 0 and are revealed gradually over the full election timer.
- Presidential polling uses stable candidate appeal with small bounded changes instead of large independent jumps.
- Parliamentary results use a stable baseline based on party rating, incumbency and coalition status, with only small bounded noise.
- Displayed vote totals use a 10,000-vote scale.
- U.S. presidential elections and second rounds no longer end immediately when a support threshold is reached. Each round runs for its full timer; second-round support and vote counts reset to 0. Players who voted in the first round can cast a new ballot in the runoff.
- The registration window pauses calendar advancement so it cannot be skipped by a rapid in-game calendar.

## Political simulation

- A generated incumbent president is selected from the ruling party and introduced through the opening political news.
- International news now rotates through a major-country pool and includes additional policy, economic and political topics.
- News entries distinguish domestic from foreign coverage.
- Russian NPC name pools no longer include North-Caucasus names in the ordinary selection path; a rare 2% path can still use them.
- Russian male politician portrait generation uses a matching rare 2% Caucasus portrait path.
- Portrait order is shuffled; dedicated Ukraine, Russia, Belarus and Israel variants are placed at the end of the player selector. NPC roster generation avoids repeated portrait IDs while unused eligible portraits remain.

## Debates

- Political opponents can invite the player to a debate no more than once every two in-game years.
- A debate lasts two real minutes and consists of four 30-second rounds.
- The player chooses one of three responses per round. The choices are scored by the server.
- Winning gives +5 political points; losing gives −5; declining has no penalty.
- The debate timer pauses while the player is offline.

## Party and new-life settings

- The player can choose a party colour that is not assigned to another party. Party colours are persisted and existing NPC party colours are not automatically reassigned.
- U.S. NPC labels use “Democratic Party of America” and “Republican Party of America”; player-entered custom party names remain unchanged.
- Starting a new life requires confirming the parliamentary chamber size again.
- Added the Ukrainian surname “Шелемаха”.

## Validation boundary

Standalone Java checks for portrait and political data passed. The seven locale JSON files parse and have the same translation-key count. A full ForgeGradle build and Minecraft runtime validation could not be completed in this environment because `services.gradle.org` could not be resolved while fetching Gradle 8.8.
