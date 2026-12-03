# elections_mod — Stage 3: Opposition, coalitions, and news

## Included in this stage

- Added a server-validated action to join or leave opposition against the current ruling party.
- The server prevents a party currently holding power from declaring opposition against itself.
- Added coalition proposals with another party. The target party can accept or reject; the acceptance chance is influenced by its relation score toward the player's party.
- Accepted coalition proposals merge any existing coalitions of both parties, mark their members as opposition to the incumbent, and improve bilateral political relations.
- Added an action to leave a coalition. Coalition membership is stored separately from opposition status.
- Added a sixth **News** tab to the Parties item while retaining all five existing tabs.
- Added recurring generated news about public affairs and party politics. Events include economic conditions, prices, infrastructure, science, education, environment, diplomacy, transport, public health, party policy statements, rating changes, opposition criticism, party congresses, and government reform announcements.
- News uses the current in-game date, is localized in Russian, English, and French, and the latest 40 entries are stored in world SavedData.
- Generated party ratings can change in response to world and political events. If the player is the incumbent, rating changes are synchronized back to the player profile.
- Added live party-directory refresh packets so the open UI reflects actions and newly generated news.
- Bumped the network protocol to 7 and calendar SavedData version to 7.

## Verification

- All three language JSON files parse successfully and contain the new Stage 3 keys.
- Java sources were passed through the Java compiler parser; no syntax diagnostics were found. Full symbol/type checking is blocked because Minecraft/Forge dependencies are not locally available.
- `./gradlew test --offline` could not start because Gradle 8.8 is not installed and `services.gradle.org` could not be resolved from this environment. The archive therefore still needs a full Forge build and in-game smoke test with Java 17 and Gradle 8.8 available.
