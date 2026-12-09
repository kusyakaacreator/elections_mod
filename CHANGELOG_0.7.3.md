# Elections Mod 0.7.3

## Character creator and election UI
- Name, surname, birthday day/month, ideology, portrait and party-colour values are now active grey buttons that respond to hover but intentionally do nothing when clicked. The adjacent arrows are the only way to change these values.
- Party colour remains visible in the creator preview and can be changed using its left/right arrows.
- Party colour markers in the executive-election candidate list now share one fixed vertical alignment column across every row.

## One-on-one debates
- Debate duration is three minutes total: three rounds of one minute each.
- Each round contains two distinct questions from one opponent. After each question, the player chooses an answer and then selects a counter-question.
- The second question in a round uses its own set of answer and counter-question options.
- The opponent's reaction depends on the player's answer/question quality. Every answer and reply can change the audience's support split.
- The screen shows only the initiator and the selected opponent, with initials/support percentages at top-left and a two-line audience-support graph at top-right.
- Evasive answers or an evasive opponent reply close the current topic for the rest of the round. A missed turn also closes the round's topic.
- Escape closes the screen without rejecting the debate. Active/pending debates can be resumed from the Parties item. Invitation text distinguishes a player-issued challenge from an invitation received from an opponent.

## NPC and election balance
- NPC names/surnames are generated from the nation's own name pool, independently of the player's chosen name and surname.
- Minority-specific Caucasus and Jewish Russian names are removed from the ordinary Russian NPC pool and are available only through rare selection branches.
- NPC ideologies are distributed across broad political families instead of following the player's chosen ideology.
- In larger candidate fields, parties with a non-zero but low appeal retain about 2–5% of simulated support rather than disappearing through normalization.

## Publicity
- Added two new daily-publicity sections: Campaign Promises and Public Initiatives, with 12 actions in each section.
- Both sections use the existing daily publicity availability/cooldown and server-authoritative rating/news updates.

## Validation
- Passed executable Java checks: `PoliticalDataTest`, `NationElectionDataTest`, `PortraitDataTest`, and `ParliamentColorsTest`.
- Passed pure-Java smoke checks for 180-second debate timing, three 60-second rounds, 15-second action windows, 2–5% low-party vote floors, and publicity catalogue category/index mapping.
- All seven locale JSON files parse and contain the same 1,016 keys.
- Changed Java files passed a delimiter-balance scan; no invalid two-argument `CompoundTag.getString()` calls remain in main Java sources.
- Full ForgeGradle build, the complete JUnit suite, and in-game testing are not verified. The Gradle 8.8 distribution could not be resolved from `services.gradle.org` in this environment. No JAR is included.
