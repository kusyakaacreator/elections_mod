# Elections Mod 0.6.2 — Stage 6: Autonomy elections and secession

## Implemented

- Added recurring four-candidate autonomy elections for Crimea (host: Ukraine, every 5 years), Gagauzia (host: Moldova, every 4 years), and Vojvodina (host: Yugoslavia/Serbia, every 4 years).
- Every autonomy ballot is generated with exactly four candidates. One candidate is always self-nominated and explicitly campaigns for independence; the other three represent regionalism, social reform, and continued union/conservatism.
- Autonomy election candidates receive names, age/gender data, portraits, and individual support percentages generated for the host country's profile.
- Added a two-week election period. The winning candidate is determined by support share; if the independence candidate wins, the region is permanently marked independent in the world save and receives an independence news entry and chat announcement.
- Players with a profile in the relevant host country can endorse one candidate once per autonomy election. The endorsement increases the chosen candidate's support by four percentage points, redistributing the remaining support proportionally while keeping the total at 100%.
- If the independence candidate does not win, the next election is scheduled on the four-/five-year cycle. Once a region becomes independent, its autonomy election cycle stops.
- Added an autonomy election screen showing the four candidates, their portraits, positions, support, next election date, influence status, and post-independence switch button.
- Added the "Switch to [new republic]" action. It changes the player's nation/profile, updates the saved player profile, and regenerates the political roster for the new republic when no other player remains in the former host country.
- Crimea, Gagauzia, and Vojvodina remain hidden in the nation selector until their corresponding region is independent. Independent-region state is synchronized to all clients, including players who have not completed character setup, so new players can select a newly independent republic.
- Added flag textures for Crimea, Gagauzia, and Vojvodina so the new republics render correctly in the nation picker.
- Preserved the existing optional Montenegro independence event and the 2006 Yugoslavia-to-Serbia transition. When that transition occurs, any Vojvodina election is retargeted from Yugoslavia to Serbia without losing its candidate/support state.
- Added complete autonomy-election, candidate platform, region/nation, news, and message translations to all seven locale files.
- Bumped the network protocol to 15 for the expanded autonomy-state packet, which now separately carries all independent regions and regions the current player may switch to.
- Added unit tests for four-candidate support math, autonomy-to-host mappings and election intervals, and nation-picker unlock behavior.

## Verification completed

- Pure-Java smoke tests passed for the Crimea, Gagauzia, Serbia/Vojvodina, and Yugoslavia/Vojvodina mappings, 4-point influence redistribution, total-support normalization, and winner selection.
- All seven locale JSON files parse and contain every new autonomy-related key.
- All three new flag resources exist and are 96x64 PNG files.
- Network serialization order for the two independent-region lists is mirrored in packet encode/decode.
- Source-level checks confirm the region election always generates four candidates and marks only the fourth candidate as self-nominated/separatist.

## Not verified in this environment

- A full Forge/Gradle build and in-game multiplayer smoke test could not be run because Gradle 8.8 and the Forge dependencies are not available in the local cache, and the environment cannot reach the Gradle distribution service. The packaged source should be validated by the user's GitHub Actions workflow before treating the build as successful.
