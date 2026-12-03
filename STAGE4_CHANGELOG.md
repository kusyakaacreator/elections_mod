# elections_mod — Stage 4: presidential and parliamentary elections

## Included

- Presidential and prime-minister candidate appeal now depends materially on the player's approval rating; AI candidates use their party's rating as the corresponding factor. Polling drift no longer immediately caps away the effect of high ratings.
- After a completed presidential / prime-minister election, a parliamentary election is scheduled exactly one in-game calendar month later.
- The presidential winner's party receives a 22% weight advantage in the parliamentary vote; coalition parties receive a small coalition factor.
- Parliamentary election polling is generated from party ratings, the incumbent advantage, coalition membership, and a small random component.
- Added proportional seat allocation with the largest-remainder method. The number of seats is configurable from 120 to 350 in the start menu and is saved in world data (default: 180).
- Added the parliamentary election screen inspired by the supplied reference: party leader portraits and vote percentages on both sides, with the parliamentary seat layout in the centre, a countdown, and the current leader.
- Added an optional second-round landslide challenge. When a player candidate loses the second round with 36% or less while the winner has at least 42%, the player is offered a challenge. Accepting has a 0.2% success chance; declining has no penalty. A successful challenge reverses the winner and ruling party.
- Parliamentary schedule, countdown, configured seat count, polling, and final seat allocation are persisted in world SavedData. A new life resets the current parliamentary cycle but keeps the world-level seat-count setting.
- Added Russian, English, and French localization for the new interface and news.
- Network protocol increased from 7 to 8 for the new packet payloads.

## Verification

- `ParliamentMath.java` and `ParliamentMathTest.java` were compiled with the available JDK and the seat-allocation test completed successfully. The test covers 120, 180, and 350 seat chambers and verifies that allocated seats sum to the selected chamber size.
- All language JSON files parse successfully and contain the new stage 4 keys.
- A full Forge 1.20.1 build and in-game test could not be run: the project requires Gradle 8.8, but `services.gradle.org` could not be resolved in this environment, and the Minecraft/Forge dependencies are not present locally. The archive is therefore a source update, not a verified playable JAR.
