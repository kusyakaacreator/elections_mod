# elections_mod — Stage 2: Parties and political roster

## Included in this stage

- Added the **Parties** item to the Elections creative tab. Using it requests the current political directory from the server.
- Added a dedicated five-tab screen: Parties, Party Leaders, Opponent Ratings, Opposition, and Attitude Toward Us.
- Added a persistent world-saved political roster with eight parties: the player's party and seven generated rival parties.
- Generated party records include ideology, leader, deputy, two potential successors, rating, relation to the player's party, and an opposition target.
- Reused generated party leaders as the rival candidates for the existing election system.
- A new life resets the political generation and creates new leaders/parties. Ordinary world relaunches retain the existing roster.
- The player's party rating and leader details are refreshed from the saved player profile when the profile changes.
- Added Parties item texture/model and localized screen labels in Russian, English, and French.
- Bumped the network protocol to 6 because the stage adds a new server-to-client packet.

## Verification

- Pending automated validation and Forge compilation. The full build must be run with the project's Gradle 8.8 distribution and Forge 1.20.1 toolchain before the archive should be treated as game-tested.
