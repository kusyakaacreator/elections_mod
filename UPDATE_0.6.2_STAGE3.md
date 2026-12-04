# Elections Mod 0.6.2 — Stage 3

## Political parties, candidate lists and election results

- Added a persistent presidential candidate history. It records all candidates who entered the first round, including those who did not qualify for the runoff. Candidates advancing to the runoff have their recorded support updated with the runoff result.
- The candidate history includes candidate name, portrait, party, ideology, support share, round, election date and winner status. Up to 160 candidate entries are retained in a world save.
- The Parties item now has a dedicated Election Results tab.
- Party rows show projected or current/last parliamentary vote share below the party name. The initial projection uses the same party-rating, incumbent and coalition factors as the parliamentary election simulation.
- The Party Leaders tab includes candidates who participated in elections, with portrait and final support. While an election is active, the current candidate roster and live support are included when the player opens the Parties item.
- Party support is also shown in the ratings, opposition and relations tabs.
- Presidential results are persisted and reported in chat: winner, party, support, opposition candidate, opposition party, support and next election date.
- Parliamentary results are reported in chat for every participating party: vote share and seats, together with the leading party, opposition and expected next election date.
- Increased the news rows' height and displayed up to three wrapped lines per news entry. Added scrolling to candidate history and the news tab.
- Changed ideology labels from ideology nouns to candidate/person labels (for example, “Либерализм” → “Либерал”).
- Updated the speed label to x1–x4 so it no longer advertises the removed x5 option.

## Validation

- All seven language JSON files parse successfully.
- Java syntax parsing of the edited files produced no syntax diagnostics.
- A complete Gradle/Forge build could not be run in this environment because the Gradle 8.8 wrapper distribution is not cached and `services.gradle.org` is unreachable. Please verify the full build in GitHub Actions.
